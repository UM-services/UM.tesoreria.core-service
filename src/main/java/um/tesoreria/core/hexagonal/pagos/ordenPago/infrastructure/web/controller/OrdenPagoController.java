package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoValidacionException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.service.OrdenPagoService;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResultado;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.NotificacionOrdenPagoPort;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.dto.OrdenPagoDetalleResponse;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.dto.OrdenPagoPreviewResponse;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.dto.OrdenPagoRequest;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.dto.OrdenPagoResponse;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.mapper.OrdenPagoDtoMapper;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping({"/pagos/ordenPago", "/api/tesoreria/core/pagos/ordenPago"})
@RequiredArgsConstructor
public class OrdenPagoController {

    private final OrdenPagoService ordenPagoService;
    private final OrdenPagoDtoMapper mapper;
    private final NotificacionOrdenPagoPort notificacionOrdenPagoPort;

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
    public ResponseEntity<Map<String, Object>> noEncontrado(RuntimeException ex) {
        return ResponseEntity.status(404).body(Map.of(
                "status", 404,
                "error", "NO_ENCONTRADO",
                "message", String.valueOf(ex.getMessage())));
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<Map<String, Object>> concurrencia(ConcurrencyFailureException ex) {
        return ResponseEntity.status(409).body(Map.of(
                "status", 409,
                "error", "CONFLICTO_CONCURRENCIA",
                "message", "Una factura de la orden está siendo modificada por otra operación; reintentá en unos instantes"));
    }

    @PostMapping("/preview")
    @RequierePermiso(value = "pagos.orden_pago.crear", permitirServicio = true)
    public ResponseEntity<OrdenPagoPreviewResponse> preview(@RequestBody OrdenPagoRequest request) {
        return ResponseEntity.ok(mapper.toResponse(ordenPagoService.preview(mapper.toDomain(request))));
    }

    @PostMapping
    @RequierePermiso(value = "pagos.orden_pago.crear", permitirServicio = true)
    public ResponseEntity<OrdenPagoResponse> crear(@RequestBody OrdenPagoRequest request) {
        OrdenPagoResultado resultado = ordenPagoService.create(mapper.toDomain(request));
        if (Boolean.TRUE.equals(request.notificar())) {
            actualizarCorreos(request);
            notificacionOrdenPagoPort.notificar(resultado.proveedorMovimientoId());
        }
        return ResponseEntity.ok(mapper.toResponse(resultado));
    }

    @GetMapping("/{proveedorMovimientoId}")
    @RequierePermiso(value = "pagos.orden_pago.consultar", permitirServicio = true)
    public ResponseEntity<OrdenPagoDetalleResponse> consultar(@PathVariable Long proveedorMovimientoId) {
        return ResponseEntity.ok(mapper.toResponse(ordenPagoService.findDetalle(proveedorMovimientoId)));
    }

    /**
     * El formulario legacy actualiza los correos del proveedor cuando se marca "Notificar".
     * Se hace fuera de la transacción del alta, igual que el formulario original.
     */
    private void actualizarCorreos(OrdenPagoRequest request) {
        if (request.proveedorId() == null) {
            return;
        }
        ordenPagoService.actualizarCorreosProveedor(request.proveedorId(), request.emailProveedor(),
                request.emailInterno());
    }
}
