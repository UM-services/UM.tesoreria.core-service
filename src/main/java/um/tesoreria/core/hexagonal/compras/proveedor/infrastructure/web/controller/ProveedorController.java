package um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import um.tesoreria.core.hexagonal.compras.proveedor.application.exception.ProveedorConflictoException;
import um.tesoreria.core.hexagonal.compras.proveedor.application.service.ProveedorService;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.Proveedor;
import um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.web.dto.ProveedorErrorResponse;
import um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.web.dto.ProveedorPageRequest;
import um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.web.dto.ProveedorPaginatedResponse;
import um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.web.dto.ProveedorRequest;
import um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.web.dto.ProveedorResponse;
import um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.web.dto.ProveedorSearchResponse;



import um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.web.mapper.ProveedorDtoMapper;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/proveedor", "/api/tesoreria/core/proveedor"})
@RequiredArgsConstructor
public class ProveedorController {

    private final ProveedorService proveedorService;
    private final ProveedorDtoMapper proveedorDtoMapper;



    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PostMapping("/page")
    public ResponseEntity<ProveedorPaginatedResponse<ProveedorResponse>> findPaginated(
            @RequestBody(required = false) ProveedorPageRequest pageRequest) {
        int page = pageRequest == null || pageRequest.page() == null ? 0 : pageRequest.page();
        int size = pageRequest == null || pageRequest.size() == null ? 50 : pageRequest.size();
        var result = proveedorService.getPaginated(page, size);
        List<ProveedorResponse> responses = result.data().stream()
                .map(proveedorDtoMapper::toResponse)
                .collect(Collectors.toList());
        ProveedorPaginatedResponse<ProveedorResponse> paginatedResponse = new ProveedorPaginatedResponse<>(
                responses, result.totalElements(), result.totalPages(), result.currentPage(), result.pageSize());
        return ResponseEntity.ok(paginatedResponse);
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<ProveedorResponse>> findAll() {
        List<ProveedorResponse> responses = proveedorService.getAll().stream()
                .map(proveedorDtoMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PostMapping("/search")
    public ResponseEntity<List<ProveedorSearchResponse>> findAllByStrings(@RequestBody List<String> conditions) {
        List<ProveedorSearchResponse> responses = proveedorService.search(conditions).stream()
                .map(proveedorDtoMapper::toSearchResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/{proveedorId}")
    public ResponseEntity<ProveedorResponse> findByProveedorId(@PathVariable Integer proveedorId) {
        return proveedorService.getByProveedorId(proveedorId)
                .map(proveedor -> ResponseEntity.ok(proveedorDtoMapper.toResponse(proveedor)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Proveedor no encontrado"));
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/cuit/{cuit}")
    public ResponseEntity<ProveedorResponse> findByCuit(@PathVariable String cuit) {
        return proveedorService.getByCuit(cuit)
                .map(proveedor -> ResponseEntity.ok(proveedorDtoMapper.toResponse(proveedor)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Proveedor no encontrado con CUIT " + cuit));
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/last")
    public ResponseEntity<ProveedorResponse> findLast() {
        return proveedorService.getLast()
                .map(proveedor -> ResponseEntity.ok(proveedorDtoMapper.toResponse(proveedor)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No hay proveedores"));
    }

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<?> add(@RequestBody ProveedorRequest proveedorRequest) {
        try {
            Proveedor proveedor = proveedorDtoMapper.toDomain(proveedorRequest);
            Proveedor createdProveedor = proveedorService.create(proveedor);
            return ResponseEntity.ok(proveedorDtoMapper.toResponse(createdProveedor));
        } catch (ProveedorConflictoException e) {
            return error(HttpStatus.CONFLICT, e);
        }
    }

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PutMapping("/{proveedorId}")
    public ResponseEntity<?> update(@RequestBody ProveedorRequest proveedorRequest, @PathVariable Integer proveedorId) {
        try {
            Proveedor proveedor = proveedorDtoMapper.toDomain(proveedorRequest);
            return proveedorService.update(proveedorId, proveedor)
                    .<ResponseEntity<?>>map(updated -> ResponseEntity.ok(proveedorDtoMapper.toResponse(updated)))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se pudo actualizar"));
        } catch (ProveedorConflictoException e) {
            return error(HttpStatus.CONFLICT, e);
        }
    }

    /**
     * Baja física. Libre: 204 sin cuerpo. Inexistente: 404. Con registros asociados: 409 con cuerpo JSON
     * (VB6 toma como éxito cualquier respuesta de cuerpo vacío, por eso el conflicto nunca va vacío).
     */
    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @DeleteMapping("/{proveedorId}")
    public ResponseEntity<?> delete(@PathVariable Integer proveedorId) {
        try {
            if (proveedorService.delete(proveedorId)) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (ProveedorConflictoException e) {
            return error(HttpStatus.CONFLICT, e);
        }
    }

    private static ResponseEntity<ProveedorErrorResponse> error(HttpStatus status, RuntimeException e) {
        return ResponseEntity.status(status)
                .body(new ProveedorErrorResponse(status.value(), status.getReasonPhrase(), e.getMessage()));
    }
}