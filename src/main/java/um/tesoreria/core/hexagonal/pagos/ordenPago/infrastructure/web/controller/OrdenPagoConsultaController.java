package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.configuration.security.RequierePermisoInterceptor;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoValidacionException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.service.OrdenPagoConsultaService;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.dto.OrdenPagoDatosRequest;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.dto.OrdenPagoResumenResponse;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.dto.OrdenPagoSearchRequest;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.mapper.OrdenPagoConsultaDtoMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Listado de órdenes de pago y edición de sus datos descriptivos (legacy `frmListadoOrdenesPago`). */
@RestController
@RequestMapping("/api/tesoreria/core/pagos/ordenPago")
@RequiredArgsConstructor
public class OrdenPagoConsultaController {

    private final OrdenPagoConsultaService service;
    private final OrdenPagoConsultaDtoMapper mapper;

    @ExceptionHandler(OrdenPagoValidacionException.class)
    public ResponseEntity<Map<String, Object>> validacion(OrdenPagoValidacionException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", 422);
        body.put("error", "VALIDACION");
        body.put("message", ex.getMessage());
        body.put("errores", ex.getErrores());
        return ResponseEntity.unprocessableEntity().body(body);
    }

    @ExceptionHandler(OrdenPagoException.class)
    public ResponseEntity<Map<String, Object>> noEncontrado(OrdenPagoException ex) {
        return ResponseEntity.status(404).body(Map.of(
                "status", 404,
                "error", "NO_ENCONTRADO",
                "message", String.valueOf(ex.getMessage())));
    }

    @PostMapping("/search")
    @RequierePermiso(value = "pagos.orden_pago.consultar", permitirServicio = true)
    public ResponseEntity<List<OrdenPagoResumenResponse>> search(
            @RequestBody OrdenPagoSearchRequest request,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        return ResponseEntity.ok(service.search(mapper.toDomain(request), userId).stream()
                .map(mapper::toResponse)
                .toList());
    }

    @PutMapping("/{proveedorMovimientoId}/datos")
    @RequierePermiso(value = "pagos.orden_pago.editar", permitirServicio = true)
    public ResponseEntity<OrdenPagoResumenResponse> updateDatos(
            @PathVariable Long proveedorMovimientoId,
            @RequestBody OrdenPagoDatosRequest request,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        return ResponseEntity.ok(mapper.toResponse(
                service.updateDatos(proveedorMovimientoId, mapper.toDomain(request), userId)));
    }
}
