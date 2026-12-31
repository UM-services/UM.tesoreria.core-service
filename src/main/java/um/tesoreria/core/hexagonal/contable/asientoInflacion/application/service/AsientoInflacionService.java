package um.tesoreria.core.hexagonal.contable.asientoInflacion.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException.Codigo;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.AsientoInflacionLinea;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.AsientoInflacionResultado;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.CoeficienteInflacionData;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.CuentaMensualInflacion;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.CuentaMovimientoInflacion;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.EjercicioInflacionData;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.VarianteInflacion;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.in.AsientoInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.in.GenerarAsientoInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.out.AsientoInflacionGateway;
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

@Service
@RequiredArgsConstructor
@Transactional
public class AsientoInflacionService implements AsientoInflacionUseCase, GenerarAsientoInflacionUseCase {

    private static final int COMPROBANTE_ASIENTO = 1;
    private static final String VINCULO = "Asiento Inflación";
    private static final String CONCEPTO = "Asiento Ajuste Inflacion";

    private final AsientoInflacionGateway gateway;

    /** Acumulado de una cuenta; {@code debitaSiPositivo} fija el sentido según el signo del importe. */
    private static final class Ajuste {
        private final int item;
        private final BigDecimal numeroCuenta;
        private final String nombre;
        private final byte debitaSiPositivo;
        private BigDecimal importe;

        private Ajuste(int item, CuentaMensualInflacion cuenta, byte debitaSiPositivo, BigDecimal importe) {
            this.item = item;
            this.numeroCuenta = cuenta.cuenta();
            this.nombre = cuenta.nombre();
            this.debitaSiPositivo = debitaSiPositivo;
            this.importe = importe;
        }

        private byte debita() {
            return importe.signum() > 0 ? debitaSiPositivo : (byte) (1 - debitaSiPositivo);
        }
    }

    @Override
    public void generateAsientoInflacionResultado(Integer ejercicioId) {
        generar(ejercicioId, VarianteInflacion.RESULTADO);
    }

    @Override
    public void generateAsientoInflacionBienesUso(Integer ejercicioId) {
        generar(ejercicioId, VarianteInflacion.BIENES_USO);
    }

    @Override
    public AsientoInflacionResultado generar(Integer ejercicioId, VarianteInflacion variante) {
        EjercicioInflacionData ejercicio = gateway.findEjercicio(ejercicioId);
        if (ejercicio == null) {
            throw new AsientoInflacionException(Codigo.EJERCICIO_INEXISTENTE,
                    "No existe el ejercicio " + ejercicioId);
        }
        if (Byte.valueOf((byte) 1).equals(ejercicio.bloqueado())) {
            throw new AsientoInflacionException(Codigo.EJERCICIO_BLOQUEADO,
                    "El ejercicio " + ejercicioId + " está bloqueado");
        }

        OffsetDateTime fecha = aInicioDeDia(ejercicio.fechaFinal());
        Integer orden = ordenContable(ejercicio, variante, fecha);
        List<Ajuste> ajustes = calcular(ejercicio, variante);

        borrarAsientoPropio(fecha, orden);
        gateway.guardarCabecera(fecha, orden, VINCULO);

        List<AsientoInflacionLinea> lineas = new ArrayList<>();
        for (Ajuste ajuste : ajustes) {
            BigDecimal importe = ajuste.importe.abs();
            if (importe.signum() == 0) {
                continue;
            }
            byte debita = ajuste.debita();
            gateway.crearLinea(CuentaMovimientoInflacion.builder()
                    .item(ajuste.item)
                    .fechaContable(fecha)
                    .ordenContable(orden)
                    .numeroCuenta(ajuste.numeroCuenta)
                    .comprobanteId(COMPROBANTE_ASIENTO)
                    .concepto(CONCEPTO)
                    .debita(debita)
                    .importe(importe)
                    .build());
            lineas.add(new AsientoInflacionLinea(ajuste.numeroCuenta, ajuste.nombre, debita, importe));
        }

        BigDecimal debe = total(lineas, (byte) 1);
        BigDecimal haber = total(lineas, (byte) 0);
        return new AsientoInflacionResultado(fecha, orden, VINCULO, debe, haber,
                debe.compareTo(haber) == 0, List.copyOf(lineas));
    }

    /** Usa el orden guardado en el ejercicio; si todavía no tiene (0), reserva uno y lo guarda. */
    private Integer ordenContable(EjercicioInflacionData ejercicio, VarianteInflacion variante,
                                  OffsetDateTime fecha) {
        Integer orden = variante == VarianteInflacion.RESULTADO
                ? ejercicio.ordenContableResultado()
                : ejercicio.ordenContableBienesUso();
        if (orden != null && orden != 0) {
            return orden;
        }
        orden = gateway.reservarOrdenContable(fecha);
        if (variante == VarianteInflacion.RESULTADO) {
            gateway.updateOrdenContableResultado(ejercicio.ejercicioId(), orden);
        } else {
            gateway.updateOrdenContableBienesUso(ejercicio.ejercicioId(), orden);
        }
        return orden;
    }

    /** Devuelve los ajustes por cuenta, en el orden en que cada cuenta apareció por primera vez. */
    private List<Ajuste> calcular(EjercicioInflacionData ejercicio, VarianteInflacion variante) {
        Periodo periodo = new Periodo(ejercicio.fechaInicio().getYear(), ejercicio.fechaInicio().getMonthValue());
        long ultimo = new Periodo(ejercicio.fechaFinal().getYear(), ejercicio.fechaFinal().getMonthValue())
                .toPeriodo();

        Map<BigDecimal, Ajuste> gastos = new LinkedHashMap<>();
        Map<BigDecimal, Ajuste> ingresos = new LinkedHashMap<>();
        Map<BigDecimal, Ajuste> bienesUso = new LinkedHashMap<>();
        AtomicInteger item = new AtomicInteger();

        while (periodo.toPeriodo() <= ultimo) {
            BigDecimal factor = resolverCoeficiente(periodo).coeficiente().subtract(BigDecimal.ONE);
            if (variante == VarianteInflacion.RESULTADO) {
                // Gastos: (haber - debe); si queda positivo acredita. Ingresos: (debe - haber); si queda positivo debita.
                acumular(gastos, gateway.findGastosByMes(periodo.getAnho(), periodo.getMes()),
                        true, factor, (byte) 0, item);
                acumular(ingresos, gateway.findIngresosByMes(periodo.getAnho(), periodo.getMes()),
                        false, factor, (byte) 1, item);
            } else {
                acumular(bienesUso, gateway.findBienesUsoByMes(periodo.getAnho(), periodo.getMes()),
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

    private void acumular(Map<BigDecimal, Ajuste> acumulado, List<CuentaMensualInflacion> cuentas,
                          boolean haberMenosDebe, BigDecimal factor, byte debitaSiPositivo, AtomicInteger item) {
        if (cuentas == null) {
            return;
        }
        for (CuentaMensualInflacion cuenta : cuentas) {
            if (cuenta.debe().compareTo(cuenta.haber()) == 0 || cuenta.nombre().contains("***")) {
                continue;
            }
            BigDecimal saldo = haberMenosDebe
                    ? cuenta.haber().subtract(cuenta.debe())
                    : cuenta.debe().subtract(cuenta.haber());
            BigDecimal importe = saldo.multiply(factor);
            Ajuste existente = acumulado.get(cuenta.cuenta());
            if (existente == null) {
                acumulado.put(cuenta.cuenta(),
                        new Ajuste(item.incrementAndGet(), cuenta, debitaSiPositivo, importe));
            } else {
                existente.importe = existente.importe.add(importe);
            }
        }
    }

    /** Mes sin registro = 1 (no se graba). Mes con coeficiente 0 = se reescribe como 1, como el legacy. */
    private CoeficienteInflacionData resolverCoeficiente(Periodo periodo) {
        CoeficienteInflacionData coeficiente = gateway
                .findCoeficiente(periodo.getAnho(), periodo.getMes())
                .orElseGet(() -> new CoeficienteInflacionData(null, periodo.getAnho(), periodo.getMes(),
                        BigDecimal.ONE));
        if (coeficiente.coeficiente() == null) {
            return coeficiente.withCoeficiente(BigDecimal.ONE);
        }
        if (coeficiente.coeficiente().signum() == 0) {
            gateway.saveCoeficiente(coeficiente.coeficienteinflacionId(), periodo.getAnho(), periodo.getMes(),
                    BigDecimal.ONE);
            return coeficiente.withCoeficiente(BigDecimal.ONE);
        }
        return coeficiente;
    }

    private void borrarAsientoPropio(OffsetDateTime fecha, Integer orden) {
        gateway.eliminarLineasAsiento(fecha, orden, COMPROBANTE_ASIENTO);
        gateway.eliminarCabecera(fecha, orden);
    }

    private static BigDecimal total(List<AsientoInflacionLinea> lineas, byte debita) {
        return lineas.stream()
                .filter(linea -> linea.debita() == debita)
                .map(AsientoInflacionLinea::importe)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static OffsetDateTime aInicioDeDia(LocalDate dia) {
        return dia == null ? null : dia.atStartOfDay().atOffset(ZoneOffset.UTC);
    }
}
