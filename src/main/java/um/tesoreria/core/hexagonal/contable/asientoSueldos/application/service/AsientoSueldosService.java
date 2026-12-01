package um.tesoreria.core.hexagonal.contable.asientoSueldos.application.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.tesoreria.core.hexagonal.contable.asiento.application.exception.AsientoException;
import um.tesoreria.core.hexagonal.contable.asiento.application.service.AsientoService;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.infrastructure.persistence.entity.AsientoEntity;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.application.exception.AsientoSueldosException;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.application.exception.AsientoSueldosException.Codigo;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosLinea;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosResultado;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.in.ConsultarAsientoSueldosUseCase;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.in.EliminarAsientoSueldosUseCase;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.in.RegistrarAsientoSueldosUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.application.service.CuentaService;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.Cuenta;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.service.CuentaMovimientoService;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;

/**
 * Asiento de sueldos generado por haberes (migración de {@code frmAsiento.frm} de bonos.vb6).
 *
 * <p>Escribe {@code movcon} con {@code comprobanteId = 1} y una cabecera {@code asiento} con el
 * vínculo {@code "Asiento de Sueldos MM/AAAA"}. No reutiliza el asiento manual: éste tiene su
 * propio vínculo y sus propias reglas de número.</p>
 *
 * <p>Paridad: el reemplazo borra las líneas del comprobante y las reinserta, como el legacy; el
 * cuadre se informa pero no se exige, porque el formulario heredado también permitía guardar un
 * asiento descuadrado.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AsientoSueldosService implements RegistrarAsientoSueldosUseCase,
        EliminarAsientoSueldosUseCase, ConsultarAsientoSueldosUseCase {

    private static final int COMPROBANTE_ASIENTO = 1;
    private static final String VINCULO = "Asiento de Sueldos";
    /**
     * Cabecera creada por la pantalla de asiento manual de tesorería sobre un asiento de sueldos
     * del legacy (que no creaba cabecera). Es compatible: el asiento se puede regenerar y la
     * cabecera pasa a tener el vínculo de sueldos.
     */
    private static final String VINCULO_MANUAL = "Registro de Asiento";

    private final AsientoService asientoService;
    private final CuentaMovimientoService cuentaMovimientoService;
    private final CuentaService cuentaService;
    private final ReservarOrdenContableUseCase reservarOrdenContable;

    @Override
    @Transactional
    public AsientoSueldosResultado registrar(OffsetDateTime fecha, Integer numero, String vinculo,
            String concepto, List<AsientoSueldosLinea> lineas) {
        OffsetDateTime f = normalizar(fecha);
        String textoVinculo = textoVinculo(vinculo, f);
        String textoConcepto = concepto == null ? "" : concepto;
        List<AsientoSueldosLinea> validas = validarLineas(lineas);
        validarCuentas(validas);

        Integer orden = numero == null ? reservarOrdenContable.reservar(f) : numero;

        AsientoEntity cabecera = cabecera(f, orden);
        if (cabecera != null && !esVinculoSueldos(cabecera.getVinculo(), textoVinculo)) {
            throw new AsientoSueldosException(Codigo.ORDEN_AJENO,
                    "El asiento " + f.toLocalDate() + "/" + orden + " tiene otro vínculo ("
                            + cabecera.getVinculo() + "); no se reemplaza");
        }

        // Borra sólo las líneas del comprobante de asiento; aborta si hay líneas ajenas.
        cuentaMovimientoService.deleteAsiento(f, orden, COMPROBANTE_ASIENTO);
        guardarCabecera(f, orden, textoVinculo, cabecera);

        List<CuentaMovimiento> movimientos = new ArrayList<>();
        int item = 0;
        for (AsientoSueldosLinea linea : validas) {
            String conceptoLinea = linea.concepto() == null || linea.concepto().isBlank()
                    ? textoConcepto
                    : linea.concepto();
            movimientos.add(cuentaMovimientoService.createCuentaMovimiento(CuentaMovimiento.builder()
                    .fechaContable(f)
                    .ordenContable(orden)
                    .item(++item)
                    .numeroCuenta(linea.numeroCuenta())
                    .debita(linea.debita())
                    .comprobanteId(COMPROBANTE_ASIENTO)
                    .concepto(conceptoLinea)
                    .importe(linea.importe())
                    .build()));
        }

        if (numero != null) {
            reservarOrdenContable.registrarUso(f, numero);
        }
        return resultado(f, orden, textoVinculo, movimientos);
    }

    @Override
    @Transactional
    public void eliminar(OffsetDateTime fecha, Integer orden) {
        OffsetDateTime f = normalizar(fecha);
        AsientoEntity cabecera = cabecera(f, orden);
        if (cabecera != null && !esVinculoSueldos(cabecera.getVinculo(), null)) {
            throw new AsientoSueldosException(Codigo.ORDEN_AJENO,
                    "El asiento " + f.toLocalDate() + "/" + orden + " no es un asiento de sueldos");
        }
        List<CuentaMovimiento> lineas = cuentaMovimientoService.findAllByAsiento(f, orden, 0, 2);
        if (lineas.isEmpty() && cabecera == null) {
            throw new AsientoSueldosException(Codigo.ASIENTO_INEXISTENTE,
                    "No existe el asiento " + f.toLocalDate() + "/" + orden);
        }
        cuentaMovimientoService.deleteAsiento(f, orden, COMPROBANTE_ASIENTO);
        if (cabecera != null) {
            asientoService.deleteByAsientoId(cabecera.getAsientoId());
        }
    }

    @Override
    public AsientoSueldosResultado consultar(OffsetDateTime fecha, Integer orden) {
        OffsetDateTime f = normalizar(fecha);
        AsientoEntity cabecera = cabecera(f, orden);
        List<CuentaMovimiento> lineas = cuentaMovimientoService.findAllByAsiento(f, orden, 0, 2);
        if (lineas.isEmpty() && cabecera == null) {
            throw new AsientoSueldosException(Codigo.ASIENTO_INEXISTENTE,
                    "No existe el asiento " + f.toLocalDate() + "/" + orden);
        }
        String vinculo = cabecera == null ? null : cabecera.getVinculo();
        return resultado(f, orden, vinculo, lineas);
    }

    private AsientoEntity cabecera(OffsetDateTime fecha, Integer orden) {
        if (orden == null) {
            return null;
        }
        try {
            return asientoService.findByAsiento(fecha, orden);
        } catch (AsientoException e) {
            return null;
        }
    }

    private void guardarCabecera(OffsetDateTime fecha, Integer orden, String vinculo, AsientoEntity existente) {
        if (existente == null) {
            asientoService.add(new AsientoEntity(null, fecha, orden, vinculo, null, null, null, null));
            return;
        }
        asientoService.update(new AsientoEntity(null, fecha, orden, vinculo, existente.getFechaContra(),
                existente.getOrdenContra(), existente.getTrackId(), null), existente.getAsientoId());
    }

    private void validarCuentas(List<AsientoSueldosLinea> lineas) {
        Set<BigDecimal> numeros = lineas.stream()
                .map(AsientoSueldosLinea::numeroCuenta)
                .collect(Collectors.toSet());
        Set<BigDecimal> existentes = cuentaService.findAllByNumeroCuentaIn(new ArrayList<>(numeros)).stream()
                .map(Cuenta::getNumeroCuenta)
                .collect(Collectors.toSet());
        List<BigDecimal> faltantes = numeros.stream().filter(numero -> !existentes.contains(numero)).toList();
        if (!faltantes.isEmpty()) {
            throw new AsientoSueldosException(Codigo.CUENTA_INEXISTENTE,
                    "Cuentas inexistentes: " + faltantes.stream().map(BigDecimal::toPlainString)
                            .collect(Collectors.joining(", ")));
        }
    }

    private static List<AsientoSueldosLinea> validarLineas(List<AsientoSueldosLinea> lineas) {
        if (lineas == null || lineas.isEmpty()) {
            throw new AsientoSueldosException(Codigo.SIN_LINEAS, "El asiento no tiene líneas");
        }
        for (AsientoSueldosLinea linea : lineas) {
            if (linea.numeroCuenta() == null || linea.numeroCuenta().signum() <= 0) {
                throw new AsientoSueldosException(Codigo.LINEA_INVALIDA, "Hay una línea sin cuenta");
            }
            if (linea.debita() == null || (linea.debita() != 0 && linea.debita() != 1)) {
                throw new AsientoSueldosException(Codigo.LINEA_INVALIDA,
                        "La línea de la cuenta " + linea.numeroCuenta() + " no indica Debe/Haber");
            }
            if (linea.importe() == null || linea.importe().signum() <= 0) {
                throw new AsientoSueldosException(Codigo.LINEA_INVALIDA,
                        "El importe de la cuenta " + linea.numeroCuenta() + " debe ser mayor que cero");
            }
        }
        return lineas;
    }

    private static boolean esVinculoSueldos(String existente, String solicitado) {
        if (existente == null || existente.isBlank()) {
            return true;
        }
        if (existente.startsWith(VINCULO)) {
            return true;
        }
        // El legacy no creaba cabecera; si alguien la creó desde el asiento manual, es compatible.
        if (VINCULO_MANUAL.equals(existente)) {
            return true;
        }
        return Objects.equals(existente, solicitado);
    }

    private static String textoVinculo(String vinculo, OffsetDateTime fecha) {
        if (vinculo != null && !vinculo.isBlank()) {
            return vinculo;
        }
        return VINCULO + " " + String.format("%02d", fecha.getMonthValue()) + "/" + fecha.getYear();
    }

    private static OffsetDateTime normalizar(OffsetDateTime fecha) {
        if (fecha == null) {
            throw new AsientoSueldosException(Codigo.LINEA_INVALIDA, "Debe indicar la fecha contable");
        }
        return fecha.toLocalDate().atStartOfDay().atOffset(ZoneOffset.UTC);
    }

    private static AsientoSueldosResultado resultado(OffsetDateTime fecha, Integer orden, String vinculo,
            List<CuentaMovimiento> movimientos) {
        BigDecimal debe = movimientos.stream()
                .filter(movimiento -> movimiento.getDebita() != null && movimiento.getDebita() == 1)
                .map(CuentaMovimiento::getImporte)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal haber = movimientos.stream()
                .filter(movimiento -> movimiento.getDebita() == null || movimiento.getDebita() == 0)
                .map(CuentaMovimiento::getImporte)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<AsientoSueldosLinea> lineas = movimientos.stream()
                .map(movimiento -> new AsientoSueldosLinea(movimiento.getNumeroCuenta(),
                        movimiento.getCuenta() == null ? null : movimiento.getCuenta().getNombre(),
                        movimiento.getDebita(), movimiento.getImporte(), movimiento.getConcepto()))
                .toList();
        return new AsientoSueldosResultado(fecha, orden, vinculo, debe, haber, debe.compareTo(haber) == 0, lineas);
    }
}
