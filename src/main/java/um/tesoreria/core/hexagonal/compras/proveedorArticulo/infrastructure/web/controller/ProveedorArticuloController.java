package um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.service.ProveedorArticuloService;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.web.dto.ProveedorArticuloAsignableRequest;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.web.dto.ProveedorArticuloResponse;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.web.mapper.ProveedorArticuloDtoMapper;

import java.util.List;

@RestController
@RequestMapping({"/proveedorArticulo", "/api/tesoreria/core/proveedorArticulo"})
@RequiredArgsConstructor
public class ProveedorArticuloController {

    private final ProveedorArticuloService service;
    private final ProveedorArticuloDtoMapper mapper;

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PostMapping("/movimiento/")
    public ResponseEntity<List<ProveedorArticuloResponse>> findAllByProveedorMovimientoIds(
            @RequestBody ProveedorArticuloAsignableRequest request) {
        return ResponseEntity.ok(service.findAllByProveedorMovimientoIds(
                        request.getProveedorMovimientoIds(), request.getAsignables()).stream()
                .map(mapper::toResponse)
                .toList());
    }
}
