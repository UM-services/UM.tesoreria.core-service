package um.tesoreria.core.service.facade;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.exception.EjercicioException;
import um.tesoreria.core.exception.OrdenPagoNoEliminableException;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.service.ProveedorMovimientoService;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.kotlin.model.Ejercicio;
import um.tesoreria.core.service.EjercicioService;
import um.tesoreria.core.service.ProveedorValorService;
import um.tesoreria.core.service.ValorMovimientoService;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Eliminación de órdenes de pago anuladas y de sueldos pendientes en 0 (`frmEliminarOrdenPago`).
 *
 * <p>Revalida siempre en el servidor y delega el borrado en {@link CompraService#deleteComprobante},
 * sin modificarla. La cascada borra, en una sola transacción: las aplicaciones de la orden
 * (`movprov_pagos`, restando su importe del `cancelado` de cada factura), por cada valor su asiento
 * (si tiene fecha contable), su libro banco (`bancomovimiento`), `movprov_detallevalores` y
 * `valorMovimiento`; el asiento propio de la orden; artículos y tracks (`movprov_detallefactura`,
 * normalmente vacíos en una orden) y por último la fila de `movprov`.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OrdenPagoEliminacionService {

    static final Integer COMPROBANTE_ORDEN_PAGO = 6;
    public static final String MOTIVO_ANULADA = "ANULADA";
    public static final String MOTIVO_SUELDO_PENDIENTE = "SUELDO_PENDIENTE";

    private final ProveedorMovimientoService proveedorMovimientoService;
    private final CompraService compraService;
    private final EjercicioService ejercicioService;
    private final ProveedorValorService proveedorValorService;
    private final ValorMovimientoService valorMovimientoService;
    private final SedeAccessValidator sedeAccessValidator;

    public record Candidata(Long proveedorMovimientoId, Integer prefijo, Long numeroComprobante,
                            OffsetDateTime fechaComprobante, String nombreBeneficiario, String concepto,
                            BigDecimal importe, OffsetDateTime fechaAnulacion, String motivo,
                            Integer geograficaId, boolean ejercicioBloqueado) {
    }

    @Transactional(readOnly = true)
    public List<Candidata> candidatas(Integer ejercicioId, Long userId) {
        Integer geografica = sedeAccessValidator.resolverGeografica(userId, null);
        boolean bloqueado = ejercicioBloqueado(ejercicioId);
        return proveedorMovimientoService.findAllEliminables(ejercicioId).stream()
                .filter(pm -> geografica == null || Objects.equals(geografica, pm.getGeograficaId()))
                .map(pm -> new Candidata(pm.getProveedorMovimientoId(), pm.getPrefijo(),
                        pm.getNumeroComprobante(), pm.getFechaComprobante(), pm.getNombreBeneficiario(),
                        pm.getConcepto(), pm.getImporte(), pm.getFechaAnulacion(), motivo(pm),
                        pm.getGeograficaId(), bloqueado))
                .sorted(Comparator.comparing(Candidata::numeroComprobante,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    /**
     * Elimina una orden de pago. Cada llamada es su propia transacción: un rechazo no deshace las
     * eliminaciones anteriores del borrado masivo.
     */
    @Transactional
    public Candidata eliminar(Long proveedorMovimientoId, Long userId) {
        return eliminar(proveedorMovimientoId, userId, null);
    }

    /** Con {@code ejercicioId} la orden debe pertenecer a ese ejercicio (el del borrado masivo). */
    @Transactional
    public Candidata eliminar(Long proveedorMovimientoId, Long userId, Integer ejercicioId) {
        ProveedorMovimiento pm = proveedorMovimientoService.findByProveedorMovimientoId(proveedorMovimientoId);
        if (ejercicioId != null && !Objects.equals(ejercicioId, pm.getPrefijo())) {
            throw new OrdenPagoNoEliminableException(OrdenPagoNoEliminableException.NO_ELIMINABLE,
                    "La orden de pago no pertenece al ejercicio " + ejercicioId);
        }
        sedeAccessValidator.validarGeografica(userId, pm.getGeograficaId());
        validarEliminable(pm);
        validarEjerciciosNoBloqueados(pm);
        Candidata eliminada = new Candidata(pm.getProveedorMovimientoId(), pm.getPrefijo(),
                pm.getNumeroComprobante(), pm.getFechaComprobante(), pm.getNombreBeneficiario(),
                pm.getConcepto(), pm.getImporte(), pm.getFechaAnulacion(), motivo(pm),
                pm.getGeograficaId(), false);
        compraService.deleteComprobante(proveedorMovimientoId);
        log.debug("Orden de pago eliminada -> {}", proveedorMovimientoId);
        return eliminada;
    }

    private void validarEliminable(ProveedorMovimiento pm) {
        boolean esOrdenPago = COMPROBANTE_ORDEN_PAGO.equals(pm.getComprobanteId()) && pm.getPrefijo() != null;
        boolean candidata = esOrdenPago && proveedorMovimientoService.findAllEliminables(pm.getPrefijo()).stream()
                .anyMatch(c -> Objects.equals(c.getProveedorMovimientoId(), pm.getProveedorMovimientoId()));
        if (!candidata) {
            throw new OrdenPagoNoEliminableException(OrdenPagoNoEliminableException.NO_ELIMINABLE,
                    "La orden de pago no está anulada ni es un sueldo pendiente en 0");
        }
    }

    private void validarEjerciciosNoBloqueados(ProveedorMovimiento pm) {
        Set<OffsetDateTime> fechas = new LinkedHashSet<>();
        fechas.add(pm.getFechaComprobante());
        fechas.add(pm.getFechaContable());
        proveedorValorService.findAllByProveedorMovimientoId(pm.getProveedorMovimientoId())
                .forEach(pv -> fechas.add(
                        valorMovimientoService.findByValorMovimientoId(pv.getValorMovimientoId()).getFechaContable()));
        List<String> bloqueados = new ArrayList<>();
        if (ejercicioBloqueado(pm.getPrefijo())) {
            bloqueados.add(String.valueOf(pm.getPrefijo()));
        }
        for (OffsetDateTime fecha : fechas) {
            if (fecha == null) {
                continue;
            }
            Ejercicio ejercicio = ejercicioPorFecha(fecha);
            if (ejercicio.getBloqueado() == 1 && !bloqueados.contains(String.valueOf(ejercicio.getEjercicioId()))) {
                bloqueados.add(String.valueOf(ejercicio.getEjercicioId()));
            }
        }
        if (!bloqueados.isEmpty()) {
            throw new OrdenPagoNoEliminableException(OrdenPagoNoEliminableException.EJERCICIO_BLOQUEADO,
                    "El ejercicio " + String.join(", ", bloqueados)
                            + " está bloqueado: la orden o sus asientos pertenecen a un ejercicio cerrado");
        }
    }

    private Ejercicio ejercicioPorFecha(OffsetDateTime fecha) {
        try {
            return ejercicioService.findByFecha(fecha);
        } catch (EjercicioException e) {
            throw new OrdenPagoNoEliminableException(OrdenPagoNoEliminableException.NO_ELIMINABLE,
                    "No existe un ejercicio para la fecha " + fecha.toLocalDate());
        }
    }

    private boolean ejercicioBloqueado(Integer ejercicioId) {
        try {
            return ejercicioService.findByEjercicioId(ejercicioId).getBloqueado() == 1;
        } catch (EjercicioException e) {
            return false;
        }
    }

    private static String motivo(ProveedorMovimiento pm) {
        return pm.getFechaAnulacion() != null ? MOTIVO_ANULADA : MOTIVO_SUELDO_PENDIENTE;
    }
}
