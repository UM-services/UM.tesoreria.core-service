package um.tesoreria.core.hexagonal.contable.asientoInflacion.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.contable.asiento.application.exception.AsientoException;
import um.tesoreria.core.hexagonal.contable.asiento.application.service.AsientoService;
import um.tesoreria.core.hexagonal.contable.asiento.domain.model.AsientoContableLinea;
import um.tesoreria.core.hexagonal.contable.asiento.domain.model.AsientoContableResultado;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.infrastructure.persistence.entity.AsientoEntity;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException.Codigo;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.VarianteInflacion;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.in.GenerarAsientoInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.exception.CoeficienteInflacionNoEncontradoException;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in.FindCoeficienteInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in.SaveCoeficienteInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.service.CuentaMovimientoService;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.model.Ejercicio;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.UpdateEjercicioUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.out.EjercicioRepository;
import um.tesoreria.core.model.view.CuentaMensual;
import um.tesoreria.core.service.view.CuentaMensualService;
import um.tesoreria.core.util.Periodo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Asientos de inflación (legacy {@code frmAsientoInflacion}, ex {@code AsientoInflacionService}).
 * Conserva el algoritmo del legacy: por cada mes del ejercicio toma el coeficiente (mes sin registro
 * = 1; mes con coeficiente 0 = se reescribe como 1) y, de cada cuenta con movimiento del mes, acumula
 * (saldo del mes) x (coeficiente - 1). El asiento se graba en la fecha final del ejercicio y se
 * regenera sobre el mismo orden contable si ya existía.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class GenerarAsientoInflacionService implements GenerarAsientoInflacionUseCase {

    private static final int COMPROBANTE_ASIENTO = 1;
    private static final String VINCULO = "Asiento Inflación";
    private static final String CONCEPTO = "Asiento Ajuste Inflacion";

    private final EjercicioRepository ejercicioRepository;
    private final UpdateEjercicioUseCase updateEjercicioUseCase;
    private final CuentaMensualService cuentaMensualService;
    private final FindCoeficienteInflacionUseCase findCoeficiente;
    private final SaveCoeficienteInflacionUseCase saveCoeficiente;
    private final CuentaMovimientoService cuentaMovimientoService;
    private final ReservarOrdenContableUseCase reservarOrdenContable;
    private final AsientoService asientoService;

    /** Acumulado de una cuenta; {@code debitaSiPositivo} fija el sentido según el signo del importe. */
    private static final class Ajuste {
        private final int item;
        private final BigDecimal numeroCuenta;
        private final String nombre;
        private final byte debitaSiPositivo;
        private BigDecimal importe;

        private Ajuste(int item, CuentaMensual cuenta, byte debitaSiPositivo, BigDecimal importe) {
            this.item = item;
            this.numeroCuenta = cuenta.getCuenta();
            this.nombre = cuenta.getNombre();
            this.debitaSiPositivo = debitaSiPositivo;
            this.importe = importe;
        }

        private byte debita() {
            return importe.signum() > 0 ? debitaSiPositivo : (byte) (1 - debitaSiPositivo);
        }
    }

    @Override
    @Transactional
    public AsientoContableResultado generar(Integer ejercicioId, VarianteInflacion variante) {
        Ejercicio ejercicio = ejercicioRepository.findByEjercicioId(ejercicioId)
                .orElseThrow(() -> new AsientoInflacionException(Codigo.EJERCICIO_INEXISTENTE,
                        "No existe el ejercicio " + ejercicioId));
        if (Byte.valueOf((byte) 1).equals(ejercicio.getBloqueado())) {
            throw new AsientoInflacionException(Codigo.EJERCICIO_BLOQUEADO,
                    "El ejercicio " + ejercicioId + " está bloqueado");
        }

        OffsetDateTime fecha = fecha(ejercicio.getFechaFinal());
        Integer orden = ordenContable(ejercicio, variante, fecha);

        List<Ajuste> ajustes = calcular(ejercicio, variante);

        borrarAsientoPropio(fecha, orden);
        guardarCabecera(fecha, orden);

        List<AsientoContableLinea> lineas = new ArrayList<>();
        for (Ajuste ajuste : ajustes) {
            BigDecimal importe = ajuste.importe.abs();
            if (importe.signum() == 0) {
                continue;
            }
            byte debita = ajuste.debita();
            cuentaMovimientoService.createCuentaMovimiento(CuentaMovimiento.builder()
                    .item(ajuste.item)
                    .fechaContable(fecha)
                    .ordenContable(orden)
                    .numeroCuenta(ajuste.numeroCuenta)
                    .comprobanteId(COMPROBANTE_ASIENTO)
                    .concepto(CONCEPTO)
                    .debita(debita)
                    .importe(importe)
                    .build());
            lineas.add(new AsientoContableLinea(ajuste.numeroCuenta, ajuste.nombre, debita, importe));
        }

        BigDecimal debe = total(lineas, (byte) 1);
        BigDecimal haber = total(lineas, (byte) 0);
        return new AsientoContableResultado(fecha, orden, VINCULO, debe, haber,
                debe.compareTo(haber) == 0, lineas);
    }

    /** Usa el orden guardado en el ejercicio; si todavía no tiene (0), reserva uno y lo guarda. */
    private Integer ordenContable(Ejercicio ejercicio, VarianteInflacion variante, OffsetDateTime fecha) {
        Integer orden = variante == VarianteInflacion.RESULTADO
                ? ejercicio.getOrdenContableResultado()
                : ejercicio.getOrdenContableBienesUso();
        if (orden != null && orden != 0) {
            return orden;
        }
        orden = reservarOrdenContable.reservar(fecha);
        // Solo la orden que cambia: el resto (null) conserva lo guardado.
        Ejercicio cambios = variante == VarianteInflacion.RESULTADO
                ? Ejercicio.builder().ordenContableResultado(orden).build()
                : Ejercicio.builder().ordenContableBienesUso(orden).build();
        updateEjercicioUseCase.updateEjercicio(ejercicio.getEjercicioId(), cambios);
        return orden;
    }

    /** Devuelve los ajustes por cuenta, en el orden en que cada cuenta apareció por primera vez. */
    private List<Ajuste> calcular(Ejercicio ejercicio, VarianteInflacion variante) {
        Periodo periodo = new Periodo(ejercicio.getFechaInicio().getYear(), ejercicio.getFechaInicio().getMonthValue());
        long ultimo = new Periodo(ejercicio.getFechaFinal().getYear(), ejercicio.getFechaFinal().getMonthValue())
                .toPeriodo();

        Map<BigDecimal, Ajuste> gastos = new LinkedHashMap<>();
        Map<BigDecimal, Ajuste> ingresos = new LinkedHashMap<>();
        Map<BigDecimal, Ajuste> bienesUso = new LinkedHashMap<>();
        AtomicInteger item = new AtomicInteger();

        while (periodo.toPeriodo() <= ultimo) {
            BigDecimal factor = coeficiente(periodo.getAnho(), periodo.getMes()).subtract(BigDecimal.ONE);
            if (variante == VarianteInflacion.RESULTADO) {
                // Gastos: (haber - debe); si queda positivo acredita. Ingresos: (debe - haber); si queda positivo debita.
                acumular(gastos, cuentaMensualService.findGastosByMes(periodo.getAnho(), periodo.getMes()),
                        true, factor, (byte) 0, item);
                acumular(ingresos, cuentaMensualService.findIngresosByMes(periodo.getAnho(), periodo.getMes()),
                        false, factor, (byte) 1, item);
            } else {
                acumular(bienesUso, cuentaMensualService.findBienesUsoByMes(periodo.getAnho(), periodo.getMes()),
                        true, factor, (byte) 0, item);
            }
            periodo.next();
        }

        List<Ajuste> todos = new ArrayList<>();
        todos.addAll(gastos.values());
        todos.addAll(ingresos.values());
        todos.addAll(bienesUso.values());
        todos.sort(Comparator.comparingInt(ajuste -> ajuste.item));
        return todos;
    }

    private void acumular(Map<BigDecimal, Ajuste> acumulado, List<CuentaMensual> cuentas, boolean haberMenosDebe,
                          BigDecimal factor, byte debitaSiPositivo, AtomicInteger item) {
        for (CuentaMensual cuenta : cuentas) {
            if (cuenta.getDebe().compareTo(cuenta.getHaber()) == 0 || cuenta.getNombre().contains("***")) {
                continue;
            }
            BigDecimal saldo = haberMenosDebe
                    ? cuenta.getHaber().subtract(cuenta.getDebe())
                    : cuenta.getDebe().subtract(cuenta.getHaber());
            BigDecimal importe = saldo.multiply(factor);
            Ajuste existente = acumulado.get(cuenta.getCuenta());
            if (existente == null) {
                acumulado.put(cuenta.getCuenta(),
                        new Ajuste(item.incrementAndGet(), cuenta, debitaSiPositivo, importe));
            } else {
                existente.importe = existente.importe.add(importe);
            }
        }
    }

    /** Mes sin registro = 1 (no se graba). Mes con coeficiente 0 = se reescribe como 1, como el legacy. */
    private BigDecimal coeficiente(Integer anho, Integer mes) {
        CoeficienteInflacion coeficiente;
        try {
            coeficiente = findCoeficiente.findByUnique(anho, mes);
        } catch (CoeficienteInflacionNoEncontradoException e) {
            return BigDecimal.ONE;
        }
        if (coeficiente.getCoeficiente() == null) {
            return BigDecimal.ONE;
        }
        if (coeficiente.getCoeficiente().signum() == 0) {
            saveCoeficiente.guardar(anho, mes, BigDecimal.ONE);
            return BigDecimal.ONE;
        }
        return coeficiente.getCoeficiente();
    }

    /**
     * Borra sólo las líneas del asiento de inflación (comprobante 1). Si el orden tuviera líneas de
     * otro comprobante, {@code deleteAsiento} aborta y no se toca nada.
     */
    private void borrarAsientoPropio(OffsetDateTime fecha, Integer orden) {
        cuentaMovimientoService.deleteAsiento(fecha, orden, COMPROBANTE_ASIENTO);
        try {
            AsientoEntity asiento = asientoService.findByAsiento(fecha, orden);
            asientoService.deleteByAsientoId(asiento.getAsientoId());
        } catch (AsientoException ignored) {
            // Sin cabecera: nada que borrar.
        }
    }

    /** Crea la cabecera del asiento de inflación (o corrige su vínculo si ya existía). */
    private void guardarCabecera(OffsetDateTime fecha, Integer orden) {
        try {
            AsientoEntity asiento = asientoService.findByAsiento(fecha, orden);
            if (!VINCULO.equals(asiento.getVinculo())) {
                asiento.setVinculo(VINCULO);
                asientoService.update(asiento, asiento.getAsientoId());
            }
            return;
        } catch (AsientoException ignored) {
            // No existe: se crea abajo.
        }
        asientoService.add(new AsientoEntity(null, fecha, orden, VINCULO, null, null, null, null));
    }

    private static BigDecimal total(List<AsientoContableLinea> lineas, byte debita) {
        return lineas.stream()
                .filter(linea -> linea.debita() == debita)
                .map(AsientoContableLinea::importe)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static OffsetDateTime fecha(LocalDate fecha) {
        return fecha.atStartOfDay().atOffset(ZoneOffset.UTC);
    }

}