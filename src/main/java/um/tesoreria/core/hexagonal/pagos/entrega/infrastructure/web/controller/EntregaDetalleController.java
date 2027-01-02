package um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.pagos.entrega.application.exception.EntregaDetalleException;
import um.tesoreria.core.hexagonal.pagos.entrega.application.service.EntregaDetalleService;
import um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.web.dto.EntregaDetalleResponse;
import um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.web.mapper.EntregaDtoMapper;

import java.util.List;

@RestController
@RequestMapping({"/entregaDetalle", "/api/tesoreria/core/entregaDetalle"})
@RequiredArgsConstructor
public class EntregaDetalleController {

    private final EntregaDetalleService service;
    private final EntregaDtoMapper mapper;

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/proveedorMovimiento/{proveedorMovimientoId}")
    public ResponseEntity<List<EntregaDetalleResponse>> findAllByProveedorMovimientoId(
            @PathVariable Long proveedorMovimientoId) {
        return ResponseEntity.ok(service.findAllByProveedorMovimientoId(proveedorMovimientoId).stream()
                .map(mapper::toResponse)
                .toList());
    }

    @RequierePermiso(value = "pagos.administrar", permitirServicio = true)
    @PostMapping("/proveedorMovimiento")
    public ResponseEntity<List<EntregaDetalleResponse>> findAllByProveedorMovimientoIds(
            @RequestBody List<Long> proveedorMovimientoIds) {
        return ResponseEntity.ok(service.findAllByProveedorMovimientoIds(proveedorMovimientoIds).stream()
                .map(mapper::toResponse)
                .toList());
    }

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/{entregaDetalleId}")
    public ResponseEntity<EntregaDetalleResponse> findByEntregaDetalleId(@PathVariable Long entregaDetalleId) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.findByEntregaDetalleId(entregaDetalleId)));
        } catch (EntregaDetalleException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
