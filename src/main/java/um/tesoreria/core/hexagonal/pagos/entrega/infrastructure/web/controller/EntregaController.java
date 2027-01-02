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
import um.tesoreria.core.hexagonal.pagos.entrega.application.exception.EntregaException;
import um.tesoreria.core.hexagonal.pagos.entrega.application.service.EntregaService;
import um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.web.dto.EntregaResponse;
import um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.web.mapper.EntregaDtoMapper;

import java.util.List;

@RestController
@RequestMapping({"/entrega", "/api/tesoreria/core/entrega"})
@RequiredArgsConstructor
public class EntregaController {

    private final EntregaService service;
    private final EntregaDtoMapper mapper;

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/detalle/{proveedorMovimientoId}")
    public ResponseEntity<List<EntregaResponse>> findAllDetalleByProveedorMovimientoId(
            @PathVariable Long proveedorMovimientoId) {
        return ResponseEntity.ok(service.findAllDetalleByProveedorMovimientoId(proveedorMovimientoId, true).stream()
                .map(mapper::toResponse)
                .toList());
    }

    @RequierePermiso(value = "pagos.administrar", permitirServicio = true)
    @PostMapping("/detalle")
    public ResponseEntity<List<EntregaResponse>> findAllDetalleByProveedorMovimientosIds(
            @RequestBody List<Long> proveedorMovimientoIds) {
        return ResponseEntity.ok(service.findAllDetalleByProveedorMovimientoIds(proveedorMovimientoIds, true).stream()
                .map(mapper::toResponse)
                .toList());
    }

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/{entregaId}")
    public ResponseEntity<EntregaResponse> findByEntregaId(@PathVariable Long entregaId) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.findByEntregaId(entregaId)));
        } catch (EntregaException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
