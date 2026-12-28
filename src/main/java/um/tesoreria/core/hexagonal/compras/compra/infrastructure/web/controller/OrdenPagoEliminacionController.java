package um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.configuration.security.RequierePermisoInterceptor;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.AsientoConflictoException;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.ContableException;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.OrdenPagoNoEliminableException;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.OrdenPagoNoEncontradaException;
import um.tesoreria.core.hexagonal.compras.compra.application.service.OrdenPagoEliminacionService;
import um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.dto.OrdenPagoEliminableResponse;
import um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.dto.OrdenPagoEliminarRequest;
import um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.dto.OrdenPagoEliminarResponse;
import um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.dto.OrdenPagoEliminarResponse.Rechazada;
import um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.mapper.OrdenPagoEliminableDtoMapper;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Mantenimiento: eliminación de órdenes de pago anuladas
 * (`frmEliminarOrdenPago`). No reemplaza ni cambia `/compra/deleteComprobante` ni
 * `/proveedorMovimiento/eliminables`, que siguen sirviendo al VB6.
 */
@RestController
@RequestMapping("/api/tesoreria/core/pagos/ordenPago/eliminables")
@RequiredArgsConstructor
@Slf4j
public class OrdenPagoEliminacionController {

    static final int MAXIMO_POR_LOTE = 200;
    private static final String CONCURRENCIA = "CONFLICTO_CONCURRENCIA";
    private static final String MENSAJE_CONCURRENCIA =
            "La orden o una de sus facturas está siendo modificada por otra operación; reintentá en unos instantes";
    private static final String MENSAJE_NO_ENCONTRADA = "La orden de pago no existe o ya fue eliminada";
    private static final String INTEGRIDAD = "CONFLICTO_INTEGRIDAD";
    private static final String MENSAJE_INTEGRIDAD =
            "La base rechazó el borrado por una referencia existente; no se hizo ningún cambio";

    private final OrdenPagoEliminacionService service;
    private final OrdenPagoEliminableDtoMapper mapper;

    @GetMapping("/{ejercicioId}")
    @RequierePermiso("pagos.orden_pago.eliminar")
    public ResponseEntity<List<OrdenPagoEliminableResponse>> candidatas(@PathVariable Integer ejercicioId,
                                                                        HttpServletRequest request) {
        return ResponseEntity.ok(service.candidatas(ejercicioId, resolveUserId(request)).stream()
                .map(mapper::toResponse)
                .toList());
    }

    @DeleteMapping("/{proveedorMovimientoId}")
    @RequierePermiso("pagos.orden_pago.eliminar")
    public ResponseEntity<?> eliminar(@PathVariable Long proveedorMovimientoId, HttpServletRequest request) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.eliminar(proveedorMovimientoId, resolveUserId(request))));
        } catch (OrdenPagoNoEncontradaException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, MENSAJE_NO_ENCONTRADA);
        } catch (OrdenPagoNoEliminableException e) {
            return conflicto(e.getCodigo(), e.getMessage());
        } catch (AsientoConflictoException e) {
            return conflicto("ASIENTO_CONFLICTO", e.getMessage());
        } catch (ContableException e) {
            return conflicto("ASIENTO_NO_ELIMINADO", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            log.warn("Orden de pago {}: integridad referencial: {}", proveedorMovimientoId, e.getMostSpecificCause().getMessage());
            return conflicto(INTEGRIDAD, MENSAJE_INTEGRIDAD);
        } catch (ConcurrencyFailureException e) {
            log.warn("Orden de pago {}: conflicto de concurrencia: {}", proveedorMovimientoId, e.getMessage());
            return conflicto(CONCURRENCIA, MENSAJE_CONCURRENCIA);
        }
    }

    /** Elimina las órdenes indicadas del ejercicio, una transacción por orden; una rechazada no frena a las demás. */
    @PostMapping("/{ejercicioId}/eliminar")
    @RequierePermiso("pagos.orden_pago.eliminar")
    public ResponseEntity<OrdenPagoEliminarResponse> eliminarVarias(@PathVariable Integer ejercicioId,
                                                                    @RequestBody OrdenPagoEliminarRequest body,
                                                                    HttpServletRequest request) {
        if (body == null || body.proveedorMovimientoIds() == null || body.proveedorMovimientoIds().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Indicá las órdenes a eliminar");
        }
        if (body.proveedorMovimientoIds().stream().anyMatch(Objects::isNull)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Hay órdenes sin identificador");
        }
        if (new LinkedHashSet<>(body.proveedorMovimientoIds()).size() > MAXIMO_POR_LOTE) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Se pueden eliminar hasta " + MAXIMO_POR_LOTE + " órdenes por vez");
        }
        Long userId = resolveUserId(request);
        List<OrdenPagoEliminableResponse> eliminadas = new ArrayList<>();
        List<Rechazada> rechazadas = new ArrayList<>();
        for (Long id : new LinkedHashSet<>(body.proveedorMovimientoIds())) {
            try {
                eliminadas.add(mapper.toResponse(service.eliminar(id, userId, ejercicioId)));
            } catch (OrdenPagoNoEliminableException e) {
                rechazadas.add(new Rechazada(id, e.getCodigo(), e.getMessage()));
            } catch (AsientoConflictoException e) {
                rechazadas.add(new Rechazada(id, "ASIENTO_CONFLICTO", e.getMessage()));
            } catch (ContableException e) {
                rechazadas.add(new Rechazada(id, "ASIENTO_NO_ELIMINADO", e.getMessage()));
            } catch (DataIntegrityViolationException e) {
                log.warn("Orden de pago {}: integridad referencial: {}", id, e.getMostSpecificCause().getMessage());
                rechazadas.add(new Rechazada(id, INTEGRIDAD, MENSAJE_INTEGRIDAD));
            } catch (ConcurrencyFailureException e) {
                log.warn("Orden de pago {}: conflicto de concurrencia: {}", id, e.getMessage());
                rechazadas.add(new Rechazada(id, CONCURRENCIA, MENSAJE_CONCURRENCIA));
            } catch (OrdenPagoNoEncontradaException e) {
                rechazadas.add(new Rechazada(id, "NO_ENCONTRADA", MENSAJE_NO_ENCONTRADA));
            } catch (ResponseStatusException e) {
                rechazadas.add(new Rechazada(id, "SIN_ALCANCE", e.getReason()));
            } catch (Exception e) {
                log.warn("No se pudo eliminar la orden de pago {}: {}", id, e.getMessage());
                rechazadas.add(new Rechazada(id, "ERROR", "No se pudo eliminar la orden de pago"));
            }
        }
        return ResponseEntity.ok(new OrdenPagoEliminarResponse(eliminadas, rechazadas));
    }

    private static ResponseEntity<Map<String, Object>> conflicto(String codigo, String mensaje) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", codigo, "message", mensaje));
    }

    private Long resolveUserId(HttpServletRequest request) {
        String header = request.getHeader(RequierePermisoInterceptor.USER_ID_HEADER);
        if (header == null || header.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(header.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
