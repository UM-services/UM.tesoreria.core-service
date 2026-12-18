/**
 *
 */
package um.tesoreria.core.service.facade;

import lombok.RequiredArgsConstructor;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.service.ProveedorMovimientoService;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.entity.ProveedorMovimientoEntity;
import um.tesoreria.core.hexagonal.comprobante.application.service.ComprobanteService;
import um.tesoreria.core.hexagonal.comprobante.domain.model.Comprobante;
import um.tesoreria.core.hexagonal.contable.asiento.application.exception.AsientoException;
import um.tesoreria.core.exception.EjercicioBloqueadoException;
import um.tesoreria.core.exception.EjercicioException;
import um.tesoreria.core.exception.facade.ContableException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contable.asiento.application.service.AsientoService;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.infrastructure.persistence.entity.AsientoEntity;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.service.CuentaMovimientoService;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.SumaCuenta;
import um.tesoreria.core.kotlin.model.*;
import um.tesoreria.core.kotlin.model.internal.AsientoInternal;
import um.tesoreria.core.service.*;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author daniel
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ContabilidadService {

    private final AsientoService asientoService;
    private final ReservarOrdenContableUseCase reservarOrdenContable;
    private final EjercicioService ejercicioService;
    private final CuentaMovimientoService cuentaMovimientoService;
    private final ComprobanteService comprobanteService;
    private final ProveedorMovimientoService proveedorMovimientoService;
    private final EntregaDetalleService entregaDetalleService;
    private final EntregaService entregaService;

    public static Boolean isSaldoDeudor(BigDecimal cuenta) {
        List<Integer> digitos = List.of(1, 4);
        return digitos.contains(cuenta.divide(new BigDecimal("10000000000.0")).intValue());
    }

    public static Boolean isSaldoAcreedor(BigDecimal cuenta) {
        return !isSaldoDeudor(cuenta);
    }

    public Ejercicio verifyEjercicio(OffsetDateTime desde, OffsetDateTime hasta) {
        log.debug("Desde -> {} - Hasta -> {}", desde, hasta);
        Ejercicio ejercicio = null;
        try {
            ejercicio = ejercicioService.findByFecha(desde);
            log.debug("Ejercicio -> {}", ejercicio.jsonify());
            OffsetDateTime fechaInicio = Objects.requireNonNull(ejercicio.getFechaInicio()).withOffsetSameInstant(ZoneOffset.UTC);
            OffsetDateTime fechaFinal = Objects.requireNonNull(ejercicio.getFechaFinal()).withOffsetSameInstant(ZoneOffset.UTC);
            if (desde.isBefore(fechaInicio)) {
                ejercicio = null;
            }
            if (hasta.isAfter(fechaFinal)) {
                ejercicio = null;
            }
        } catch (EjercicioException e) {
            log.debug(e.getMessage());
        }
        return ejercicio;
    }

    public List<BigDecimal> saldoInicial(BigDecimal cuenta, Ejercicio ejercicio, OffsetDateTime desde) {
        OffsetDateTime ejercicioInicio = Objects.requireNonNull(ejercicio.getFechaInicio()).withOffsetSameInstant(ZoneOffset.UTC);
        // Calcula saldo de asiento de apertura
        List<BigDecimal> saldos = saldoPeriodo(cuenta, ejercicioInicio, ejercicioInicio, (byte) 1);

        if (desde.isEqual(ejercicioInicio)) {
            return Arrays.asList(saldos.get(0), saldos.get(1));
        }
        // Suma los movimientos hasta el día anterior a desde
        BigDecimal saldoDeudor = saldos.get(0);
        BigDecimal saldoAcreedor = saldos.get(1);
        saldos = saldoPeriodo(cuenta, ejercicioInicio, desde.minusDays(1), (byte) 0);
        saldoDeudor = saldoDeudor.add(saldos.get(0));
        saldoAcreedor = saldoAcreedor.add(saldos.get(1));
        return Arrays.asList(saldoDeudor, saldoAcreedor);
    }

    public List<BigDecimal> saldoPeriodo(BigDecimal numeroCuenta, OffsetDateTime desde, OffsetDateTime hasta, Byte apertura) {
        List<CuentaMovimiento> saldos = cuentaMovimientoService.findAllByNumeroCuentaAndFechaContableBetweenAndApertura(numeroCuenta, desde, hasta, apertura);
        BigDecimal saldoDeudor = saldos.stream().filter(total -> total.getDebita() == 1).map(CuentaMovimiento::getImporte).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal saldoAcreedor = saldos.stream().filter(total -> total.getDebita() == 0).map(CuentaMovimiento::getImporte).reduce(BigDecimal.ZERO, BigDecimal::add);
        return Arrays.asList(saldoDeudor, saldoAcreedor);
    }

    /** Clave para cruzar cuentas de distintas consultas sin depender de la escala del número. */
    public static BigDecimal claveCuenta(BigDecimal numeroCuenta) {
        return numeroCuenta.stripTrailingZeros();
    }

    /**
     * Saldo inicial y movimientos del período de <b>todas</b> las cuentas con movimientos, en tres consultas
     * agrupadas. Es el mismo resultado que llamar, cuenta por cuenta, a {@link #saldoInicial} y {@link #saldoPeriodo}:
     * <ul>
     *   <li>saldo inicial = asiento de apertura del día de inicio del ejercicio + movimientos sin apertura desde el
     *   inicio del ejercicio hasta el día anterior a {@code desde} (si {@code desde} es el inicio, sólo la apertura);</li>
     *   <li>período = movimientos sin apertura entre {@code desde} y {@code hasta}.</li>
     * </ul>
     * Las cuentas sin movimientos no figuran en el mapa; la clave es {@link #claveCuenta}.
     */
    public Map<BigDecimal, SaldosCuenta> saldosPorCuenta(Ejercicio ejercicio, OffsetDateTime desde, OffsetDateTime hasta) {
        OffsetDateTime ejercicioInicio = Objects.requireNonNull(ejercicio.getFechaInicio()).withOffsetSameInstant(ZoneOffset.UTC);
        Map<BigDecimal, SaldosCuenta> saldos = new HashMap<>();
        acumular(saldos, cuentaMovimientoService.sumarPorCuenta(ejercicioInicio, ejercicioInicio, (byte) 1), true);
        if (!desde.isEqual(ejercicioInicio)) {
            acumular(saldos, cuentaMovimientoService.sumarPorCuenta(ejercicioInicio, desde.minusDays(1), (byte) 0), true);
        }
        acumular(saldos, cuentaMovimientoService.sumarPorCuenta(desde, hasta, (byte) 0), false);
        return saldos;
    }

    private void acumular(Map<BigDecimal, SaldosCuenta> saldos, List<SumaCuenta> sumas, boolean inicial) {
        for (SumaCuenta suma : sumas) {
            saldos.merge(claveCuenta(suma.numeroCuenta()),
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

    /**
     * @deprecated la numeración se reserva con {@link ReservarOrdenContableUseCase}, que bloquea
     * la secuencia por fecha y no reutiliza números reservados por otros comprobantes. Se mantiene
     * sólo como fachada para los llamadores legacy de este servicio.
     */
    @Deprecated
    public AsientoInternal nextAsiento(OffsetDateTime fechaContable, List<AsientoInternal> asientos) {
        log.debug("Processing ContabilidadService.nextAsiento (delegado a secuencia)");
        return new AsientoInternal(fechaContable, reservarOrdenContable.reservar(fechaContable),
                BigDecimal.ZERO, BigDecimal.ZERO);
    }

    @Transactional
    public Boolean deleteAsiento(OffsetDateTime fechaContable, Integer ordenContable) throws EjercicioBloqueadoException {
        log.debug("Processing deleteAsiento");
        try {
            Ejercicio ejercicio = ejercicioService.findByFecha(fechaContable);
            if (ejercicio == null || ejercicio.getBloqueado() == 1) {
                throw new EjercicioBloqueadoException(fechaContable);
            }
            cuentaMovimientoService.deleteAsiento(fechaContable, ordenContable);
            try {
                AsientoEntity asiento = asientoService.findByAsiento(fechaContable, ordenContable);
                asientoService.deleteByAsientoId(asiento.getAsientoId());
            } catch (AsientoException ignored) {
                log.debug(ignored.getMessage());
            }
            return true;
        } catch (EjercicioBloqueadoException e) {
            log.debug("Error Ejercicio {}", e.getMessage());
            return false;
        }
    }

    /**
     * Borra el asiento sólo si todas sus líneas son del comprobante indicado. Si hay líneas de
     * otro comprobante aborta con {@code AsientoConflictoException} (no borra nada).
     */
    @Transactional
    public Boolean deleteAsiento(OffsetDateTime fechaContable, Integer ordenContable, Integer comprobanteId) {
        log.debug("Processing deleteAsiento comprobante {}", comprobanteId);
        try {
            Ejercicio ejercicio = ejercicioService.findByFecha(fechaContable);
            if (ejercicio == null || ejercicio.getBloqueado() == 1) {
                throw new EjercicioBloqueadoException(fechaContable);
            }

            cuentaMovimientoService.deleteAsiento(fechaContable, ordenContable, comprobanteId);

            try {
                AsientoEntity asiento = asientoService.findByAsiento(fechaContable, ordenContable);
                asientoService.deleteByAsientoId(asiento.getAsientoId());
            } catch (AsientoException ignored) {
                log.debug(ignored.getMessage());
            }

            return true;
        } catch (EjercicioBloqueadoException e) {
            log.debug("Error Ejercicio {}", e.getMessage());
            return false;
        }
    }

    @Transactional
    public Boolean deleteAsientoDesde(OffsetDateTime fechaContable, Integer ordenContable, Integer item) {
        log.debug("Processing deleteAsientoDesde");

        try {
            // Verify ejercicio and check if blocked
            Ejercicio ejercicio = ejercicioService.findByFecha(fechaContable);
            if (ejercicio == null || ejercicio.getBloqueado() == 1) {
                throw new EjercicioBloqueadoException(fechaContable);
            }

            // Delete asiento if exists
            try {
                AsientoEntity asiento = asientoService.findByAsiento(fechaContable, ordenContable);
                log.debug("Asiento -> {}", asiento.jsonify());
                asientoService.deleteByAsientoId(asiento.getAsientoId());
            } catch (AsientoException ignored) {
                log.debug(ignored.getMessage());
            }

            // Batch delete cuenta movimientos
            List<Long> cuentaMovimientoIds = cuentaMovimientoService
                    .findAllByAsiento(fechaContable, ordenContable, item, 2)
                    .stream()
//                .peek(this::logCuentaMovimiento)
                    .map(CuentaMovimiento::getCuentaMovimientoId)
                    .toList();

            cuentaMovimientoService.deleteAllByCuentaMovimientoIdIn(cuentaMovimientoIds);

            return true;

        } catch (EjercicioBloqueadoException e) {
            log.debug("Error Ejercicio {}", e.getMessage());
            return false;
        } catch (Exception e) {
            log.error("Unexpected error in deleteAsientoDesde", e);
            return false;
        }
    }

    @Transactional
    public void contraAsiento(OffsetDateTime fechaContable, Integer ordenContable, AsientoInternal asientoInternalContra) {
        if (tieneContraAsiento(fechaContable, ordenContable)) {
            throw new ContableException(fechaContable, ordenContable);
        }

        Comprobante comprobante = comprobanteService.findByTipoTransaccionId(99);

        if (comprobante == null) {
            throw new ContableException(fechaContable, ordenContable);
        }

        List<CuentaMovimiento> cuentaMovimientos = cuentaMovimientoService.findAllByAsiento(fechaContable, ordenContable, 0, 2);
        AsientoInternal mem = nextAsiento(asientoInternalContra.getFechaContable(), null);
        asientoInternalContra.setOrdenContable(mem.getOrdenContable());

        AsientoEntity asiento = null;
        try {
            asiento = asientoService.findByAsiento(fechaContable, ordenContable);
            asiento.setFechaContra(asientoInternalContra.getFechaContable());
            asiento.setOrdenContra(asientoInternalContra.getOrdenContable());
            asiento = asientoService.update(asiento, asiento.getAsientoId());
        } catch (AsientoException e) {
            asiento = new AsientoEntity(null, fechaContable, ordenContable, "contraasiento", asientoInternalContra.getFechaContable(), asientoInternalContra.getOrdenContable(), null, null);
            asiento = asientoService.add(asiento);
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String vinculo = MessageFormat.format("Contraasiento de ASIENTO {0} - {1}", fechaContable.format(formatter), ordenContable);
        asiento = new AsientoEntity(null, asientoInternalContra.getFechaContable(), asientoInternalContra.getOrdenContable(), vinculo, null, null, null, null);
        asiento = asientoService.add(asiento);

        for (CuentaMovimiento cuentaMovimiento : cuentaMovimientos) {
            cuentaMovimiento.setCuentaMovimientoId(null);
            cuentaMovimiento.setFechaContable(asientoInternalContra.getFechaContable());
            cuentaMovimiento.setOrdenContable(asientoInternalContra.getOrdenContable());
            cuentaMovimiento.setDebita((byte) (1 - cuentaMovimiento.getDebita()));
            cuentaMovimiento = cuentaMovimientoService.createCuentaMovimiento(cuentaMovimiento);
        }
    }

    private Boolean tieneContraAsiento(OffsetDateTime fechaContable, Integer ordenContable) {
        try {
            AsientoEntity asiento = asientoService.findByAsiento(fechaContable, ordenContable);
            if (asiento.getFechaContra() != null) {
                return true;
            }
        } catch (AsientoException e) {
            log.debug(e.getMessage());
        }
        return false;
    }

    @Transactional
    public void saveAsiento(OffsetDateTime fechaContable, Integer ordenContable, Long proveedorMovimientoId, String vinculo, List<CuentaMovimiento> cuentaMovimientos) {
        Ejercicio ejercicio = ejercicioService.findByFecha(fechaContable);
        if (ejercicio.getBloqueado() == 1) {
            throw new EjercicioBloqueadoException(fechaContable);
        }
        int item = 0;

        AsientoEntity asiento = new AsientoEntity(null, fechaContable, ordenContable, vinculo, null, null, null, null);
        asiento = asientoService.add(asiento);

        for (CuentaMovimiento cuentaMovimiento : cuentaMovimientos) {
            cuentaMovimiento.setFechaContable(fechaContable);
            cuentaMovimiento.setOrdenContable(ordenContable);
            cuentaMovimiento.setItem(++item);
            cuentaMovimiento.setProveedorMovimientoId(proveedorMovimientoId);
            cuentaMovimiento = cuentaMovimientoService.createCuentaMovimiento(cuentaMovimiento);
        }
        // No se llama a deleteAsientoDesde: ese método legacy borra la cabecera recién creada y
        // deja movcon huérfano. El orden ya viene reservado y libre por ReservarOrdenContableUseCase.
    }

    @Transactional
    public Boolean ajusteAsientoCosto(Long proveedorMovimientoIdFactura) {

        List<Long> proveedorMovimientoIds = proveedorMovimientoService.findDistinctProveedorMovimientoIdsForCostAdjustment();
        log.debug("proveedorMovimientoIds -> {}", proveedorMovimientoIds);

        for (Long proveedorMovimientoId : proveedorMovimientoIds) {

//            ProveedorMovimiento proveedorMovimiento = proveedorMovimientoService.findByProveedorMovimientoId(proveedorMovimientoIdFactura);
            ProveedorMovimiento proveedorMovimiento = proveedorMovimientoService.findByProveedorMovimientoId(proveedorMovimientoId);
            if (Objects.requireNonNull(proveedorMovimiento.getFechaComprobante()).isBefore(OffsetDateTime.of(2023, 3, 1, 0, 0, 0, 0, ZoneOffset.UTC))) {
                log.debug("Movimiento previo al 01/03/2023");
                continue;
//                return false;
            }
            for (ProveedorArticulo proveedorArticulo : Objects.requireNonNull(proveedorMovimiento.getProveedorArticulos())) {
                for (EntregaDetalle entregaDetalle : entregaDetalleService.findAllByProveedorArticuloId(proveedorArticulo.getProveedorArticuloId())) {
                    if (Objects.requireNonNull(Objects.requireNonNull(entregaDetalle.getEntrega()).getFechaContable()).isEqual(proveedorMovimiento.getFechaComprobante())) {
                        log.debug("Fecha de comprobante y de asiento de asignación de costos iguales");
                        continue;
//                        return false;
                    }
                    OffsetDateTime sourceDate = entregaDetalle.getEntrega().getFechaContable();
                    OffsetDateTime targetDate = proveedorMovimiento.getFechaComprobante();
                    Integer sourceNumber = entregaDetalle.getEntrega().getOrdenContable();
                    var next = this.nextAsiento(targetDate, null);
                    int targetNumber = next.getOrdenContable();
                    // Anulando relación con el asiento
                    log.debug("Anulando relación con el asiento");
                    var entrega = entregaDetalle.getEntrega();
                    entrega.setFechaContable(null);
                    entrega.setOrdenContable(0);
                    entrega = entregaService.update(entrega, entrega.getEntregaId());
                    // Actualizando el asiento
                    for (CuentaMovimiento cuentaMovimiento : cuentaMovimientoService.findAllByAsiento(sourceDate, sourceNumber, 0, 2)) {
                        log.debug("CuentaMovimiento -> {}", cuentaMovimiento.jsonify());
                        log.debug("Actualizando el asiento");
                        cuentaMovimiento.setFechaContable(targetDate);
                        cuentaMovimiento.setOrdenContable(targetNumber);
                        cuentaMovimiento = cuentaMovimientoService.updateCuentaMovimiento(cuentaMovimiento, cuentaMovimiento.getCuentaMovimientoId());
                        log.debug("CuentaMovimiento -> {}", cuentaMovimiento.jsonify());
                    }
                    // Actualizando relación con el asiento
                    log.debug("Actualizando relación con el asiento");
                    entrega.setFechaContable(targetDate);
                    entrega.setOrdenContable(targetNumber);
                    entrega = entregaService.update(entrega, entrega.getEntregaId());
                }
            }
        }
        return true;
    }

}