package um.tesoreria.core.hexagonal.contable.contabilidad.application.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contable.contabilidad.application.exception.ContableException;
import um.tesoreria.core.hexagonal.contable.contabilidad.application.exception.EjercicioBloqueadoException;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.AsientoContable;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.CuentaMovimientoData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.EntregaDetalleData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.EjercicioContable;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.SaldosCuenta;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.SumaCuentaData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.ports.in.ContabilidadUseCase;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.ports.out.ContabilidadGateway;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.service.ContabilidadCalculos;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class ContabilidadService implements ContabilidadUseCase {

    private final ContabilidadGateway gateway;

    public static Boolean isSaldoDeudor(BigDecimal cuenta) {
        return ContabilidadCalculos.isSaldoDeudor(cuenta);
    }

    public static Boolean isSaldoAcreedor(BigDecimal cuenta) {
        return ContabilidadCalculos.isSaldoAcreedor(cuenta);
    }

    public static BigDecimal claveCuenta(BigDecimal numeroCuenta) {
        return ContabilidadCalculos.claveCuenta(numeroCuenta);
    }

    @Override
    public EjercicioContable verifyEjercicio(OffsetDateTime desde, OffsetDateTime hasta) {
        log.debug("Desde -> {} - Hasta -> {}", desde, hasta);
        EjercicioContable ejercicio = gateway.findEjercicioByFecha(aDia(desde)).orElse(null);
        if (ejercicio == null) {
            return null;
        }
        log.debug("Ejercicio -> {}", ejercicio);
        OffsetDateTime fechaInicio = aInicioDeDia(Objects.requireNonNull(ejercicio.getFechaInicio()));
        OffsetDateTime fechaFinal = aInicioDeDia(Objects.requireNonNull(ejercicio.getFechaFinal()));
        if (desde.isBefore(fechaInicio)) {
            ejercicio = null;
        }
        if (hasta.isAfter(fechaFinal)) {
            ejercicio = null;
        }
        return ejercicio;
    }

    @Override
    public List<BigDecimal> saldoInicial(BigDecimal cuenta, EjercicioContable ejercicio, OffsetDateTime desde) {
        OffsetDateTime ejercicioInicio = aInicioDeDia(Objects.requireNonNull(ejercicio.getFechaInicio()));
        List<BigDecimal> saldos = saldoPeriodo(cuenta, ejercicioInicio, ejercicioInicio, (byte) 1);
        if (desde.isEqual(ejercicioInicio)) {
            return Arrays.asList(saldos.get(0), saldos.get(1));
        }
        BigDecimal saldoDeudor = saldos.get(0);
        BigDecimal saldoAcreedor = saldos.get(1);
        saldos = saldoPeriodo(cuenta, ejercicioInicio, desde.minusDays(1), (byte) 0);
        saldoDeudor = saldoDeudor.add(saldos.get(0));
        saldoAcreedor = saldoAcreedor.add(saldos.get(1));
        return Arrays.asList(saldoDeudor, saldoAcreedor);
    }

    @Override
    public List<BigDecimal> saldoPeriodo(BigDecimal numeroCuenta, OffsetDateTime desde, OffsetDateTime hasta,
                                         Byte apertura) {
        List<CuentaMovimientoData> saldos = gateway
                .findAllByNumeroCuentaAndFechaContableBetweenAndApertura(numeroCuenta, desde, hasta, apertura);
        BigDecimal saldoDeudor = saldos.stream().filter(total -> total.getDebita() == 1)
                .map(CuentaMovimientoData::getImporte).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal saldoAcreedor = saldos.stream().filter(total -> total.getDebita() == 0)
                .map(CuentaMovimientoData::getImporte).reduce(BigDecimal.ZERO, BigDecimal::add);
        return Arrays.asList(saldoDeudor, saldoAcreedor);
    }

    @Override
    public Map<BigDecimal, SaldosCuenta> saldosPorCuenta(EjercicioContable ejercicio, OffsetDateTime desde,
                                                         OffsetDateTime hasta) {
        OffsetDateTime ejercicioInicio = aInicioDeDia(Objects.requireNonNull(ejercicio.getFechaInicio()));
        Map<BigDecimal, SaldosCuenta> saldos = new HashMap<>();
        acumular(saldos, gateway.sumarPorCuenta(ejercicioInicio, ejercicioInicio, (byte) 1), true);
        if (!desde.isEqual(ejercicioInicio)) {
            acumular(saldos, gateway.sumarPorCuenta(ejercicioInicio, desde.minusDays(1), (byte) 0), true);
        }
        acumular(saldos, gateway.sumarPorCuenta(desde, hasta, (byte) 0), false);
        return saldos;
    }

    private void acumular(Map<BigDecimal, SaldosCuenta> saldos, List<SumaCuentaData> sumas, boolean inicial) {
        for (SumaCuentaData suma : sumas) {
            saldos.merge(ContabilidadCalculos.claveCuenta(suma.numeroCuenta()),
                    inicial
                            ? new SaldosCuenta(suma.debitos(), suma.creditos(), BigDecimal.ZERO, BigDecimal.ZERO)
                            : new SaldosCuenta(BigDecimal.ZERO, BigDecimal.ZERO, suma.debitos(), suma.creditos()),
                    (actual, nuevo) -> new SaldosCuenta(
                            actual.inicialDebitos().add(nuevo.inicialDebitos()),
                            actual.inicialCreditos().add(nuevo.inicialCreditos()),
                            actual.debitos().add(nuevo.debitos()),
                            actual.creditos().add(nuevo.creditos())));
        }
    }

    @Override
    public AsientoContable nextAsiento(OffsetDateTime fechaContable, List<AsientoContable> asientos) {
        log.debug("Processing ContabilidadService.nextAsiento (delegado a secuencia)");
        return new AsientoContable(fechaContable, gateway.reservarOrdenContable(fechaContable),
                BigDecimal.ZERO, BigDecimal.ZERO);
    }

    @Override
    @Transactional
    public Boolean deleteAsiento(OffsetDateTime fechaContable, Integer ordenContable) {
        log.debug("Processing deleteAsiento");
        try {
            EjercicioContable ejercicio = gateway.findEjercicioByFecha(aDia(fechaContable)).orElse(null);
            if (ejercicio == null || ejercicio.getBloqueado() == 1) {
                throw new EjercicioBloqueadoException(fechaContable);
            }
            gateway.deleteCuentaMovimientoAsiento(fechaContable, ordenContable);
            gateway.deleteAsiento(fechaContable, ordenContable);
            return true;
        } catch (EjercicioBloqueadoException e) {
            log.debug("Error Ejercicio {}", e.getMessage());
            return false;
        }
    }

    @Override
    @Transactional
    public Boolean deleteAsiento(OffsetDateTime fechaContable, Integer ordenContable, Integer comprobanteId) {
        log.debug("Processing deleteAsiento comprobante {}", comprobanteId);
        try {
            EjercicioContable ejercicio = gateway.findEjercicioByFecha(aDia(fechaContable)).orElse(null);
            if (ejercicio == null || ejercicio.getBloqueado() == 1) {
                throw new EjercicioBloqueadoException(fechaContable);
            }
            gateway.deleteCuentaMovimientoAsiento(fechaContable, ordenContable, comprobanteId);
            gateway.deleteAsiento(fechaContable, ordenContable);
            return true;
        } catch (EjercicioBloqueadoException e) {
            log.debug("Error Ejercicio {}", e.getMessage());
            return false;
        }
    }

    @Override
    @Transactional
    public Boolean deleteAsientoDesde(OffsetDateTime fechaContable, Integer ordenContable, Integer item) {
        log.debug("Processing deleteAsientoDesde");
        try {
            EjercicioContable ejercicio = gateway.findEjercicioByFecha(aDia(fechaContable)).orElse(null);
            if (ejercicio == null || ejercicio.getBloqueado() == 1) {
                throw new EjercicioBloqueadoException(fechaContable);
            }
            gateway.deleteAsiento(fechaContable, ordenContable);
            List<Long> cuentaMovimientoIds = gateway.findAllByAsiento(fechaContable, ordenContable, item, 2)
                    .stream()
                    .map(CuentaMovimientoData::getCuentaMovimientoId)
                    .toList();
            gateway.deleteAllCuentaMovimientoByIdIn(cuentaMovimientoIds);
            return true;
        } catch (EjercicioBloqueadoException e) {
            log.debug("Error Ejercicio {}", e.getMessage());
            return false;
        } catch (Exception e) {
            log.error("Unexpected error in deleteAsientoDesde", e);
            return false;
        }
    }

    @Override
    @Transactional
    public void contraAsiento(OffsetDateTime fechaContable, Integer ordenContable, AsientoContable asientoInternalContra) {
        if (tieneContraAsiento(fechaContable, ordenContable)) {
            throw new ContableException(fechaContable, ordenContable);
        }
        if (!gateway.existsComprobanteTipoTransaccion(99)) {
            throw new ContableException(fechaContable, ordenContable);
        }
        List<CuentaMovimientoData> cuentaMovimientos = gateway.findAllByAsiento(fechaContable, ordenContable, 0, 2);
        AsientoContable mem = nextAsiento(asientoInternalContra.getFechaContable(), null);
        asientoInternalContra.setOrdenContable(mem.getOrdenContable());

        gateway.markContra(fechaContable, ordenContable, asientoInternalContra.getFechaContable(),
                asientoInternalContra.getOrdenContable());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String vinculo = MessageFormat.format("Contraasiento de ASIENTO {0} - {1}",
                fechaContable.format(formatter), ordenContable);
        gateway.createAsiento(asientoInternalContra.getFechaContable(), asientoInternalContra.getOrdenContable(),
                vinculo, null);

        for (CuentaMovimientoData cuentaMovimiento : cuentaMovimientos) {
            cuentaMovimiento.setCuentaMovimientoId(null);
            cuentaMovimiento.setFechaContable(asientoInternalContra.getFechaContable());
            cuentaMovimiento.setOrdenContable(asientoInternalContra.getOrdenContable());
            cuentaMovimiento.setDebita((byte) (1 - cuentaMovimiento.getDebita()));
            gateway.createCuentaMovimiento(cuentaMovimiento);
        }
    }

    private Boolean tieneContraAsiento(OffsetDateTime fechaContable, Integer ordenContable) {
        if (gateway.hasContra(fechaContable, ordenContable)) {
            return true;
        }
        return false;
    }

    @Override
    @Transactional
    public void saveAsiento(OffsetDateTime fechaContable, Integer ordenContable, Long proveedorMovimientoId,
                            String vinculo, List<CuentaMovimientoData> cuentaMovimientos) {
        EjercicioContable ejercicio = gateway.findEjercicioByFecha(aDia(fechaContable))
                .orElseThrow(() -> new IllegalStateException("No hay ejercicio para la fecha " + fechaContable));
        if (ejercicio.getBloqueado() == 1) {
            throw new EjercicioBloqueadoException(fechaContable);
        }
        int item = 0;
        gateway.createAsiento(fechaContable, ordenContable, vinculo, null);
        for (CuentaMovimientoData cuentaMovimiento : cuentaMovimientos) {
            cuentaMovimiento.setFechaContable(fechaContable);
            cuentaMovimiento.setOrdenContable(ordenContable);
            cuentaMovimiento.setItem(++item);
            cuentaMovimiento.setProveedorMovimientoId(proveedorMovimientoId);
            gateway.createCuentaMovimiento(cuentaMovimiento);
        }
    }

    @Override
    @Transactional
    public Boolean ajusteAsientoCosto(Long proveedorMovimientoIdFactura) {
        List<Long> proveedorMovimientoIds = gateway.findProveedorMovimientoIdsForCostAdjustment();
        log.debug("proveedorMovimientoIds -> {}", proveedorMovimientoIds);
        for (Long proveedorMovimientoId : proveedorMovimientoIds) {
            var proveedorMovimiento = gateway.findProveedorMovimiento(proveedorMovimientoId)
                    .orElseThrow(() -> new IllegalStateException(
                            "Cannot find ProveedorMovimiento " + proveedorMovimientoId));
            if (Objects.requireNonNull(proveedorMovimiento.getFechaComprobante())
                    .isBefore(OffsetDateTime.of(2023, 3, 1, 0, 0, 0, 0, ZoneOffset.UTC))) {
                log.debug("Movimiento previo al 01/03/2023");
                continue;
            }
            for (var proveedorArticulo : Objects.requireNonNull(proveedorMovimiento.getProveedorArticulos())) {
                for (EntregaDetalleData entregaDetalle : gateway
                        .findEntregaDetallesByProveedorArticuloId(proveedorArticulo.getProveedorArticuloId())) {
                    var entrega = gateway.findEntrega(entregaDetalle.getEntregaId())
                            .orElseThrow(() -> new IllegalStateException(
                                    "Cannot find Entrega " + entregaDetalle.getEntregaId()));
                    if (Objects.requireNonNull(entrega.getFechaContable())
                            .isEqual(proveedorMovimiento.getFechaComprobante())) {
                        log.debug("Fecha de comprobante y de asiento de asignación de costos iguales");
                        continue;
                    }
                    OffsetDateTime sourceDate = entrega.getFechaContable();
                    OffsetDateTime targetDate = proveedorMovimiento.getFechaComprobante();
                    Integer sourceNumber = entrega.getOrdenContable();
                    var next = this.nextAsiento(targetDate, null);
                    int targetNumber = next.getOrdenContable();
                    log.debug("Anulando relación con el asiento");
                    gateway.updateEntregaAsiento(entrega.getEntregaId(), null, 0);
                    for (CuentaMovimientoData cuentaMovimiento : gateway.findAllByAsiento(sourceDate, sourceNumber, 0,
                            2)) {
                        gateway.moveCuentaMovimiento(cuentaMovimiento.getCuentaMovimientoId(), targetDate,
                                targetNumber);
                    }
                    log.debug("Actualizando relación con el asiento");
                    gateway.updateEntregaAsiento(entrega.getEntregaId(), targetDate, targetNumber);
                }
            }
        }
        return true;
    }

    private static LocalDate aDia(OffsetDateTime fecha) {
        return fecha == null ? null : fecha.withOffsetSameInstant(ZoneOffset.UTC).toLocalDate();
    }

    private static OffsetDateTime aInicioDeDia(LocalDate dia) {
        return dia == null ? null : dia.atStartOfDay().atOffset(ZoneOffset.UTC);
    }

}
