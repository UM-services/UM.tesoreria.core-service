package um.tesoreria.core.hexagonal.dependencias.provincia.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.dependencias.provincia.application.exception.ProvinciaException;
import um.tesoreria.core.hexagonal.dependencias.provincia.application.service.ProvinciaService;
import um.tesoreria.core.hexagonal.dependencias.provincia.infrastructure.web.dto.ProvinciaRequest;
import um.tesoreria.core.hexagonal.dependencias.provincia.infrastructure.web.dto.ProvinciaResponse;
import um.tesoreria.core.hexagonal.dependencias.provincia.infrastructure.web.mapper.ProvinciaDtoMapper;

import java.util.List;

@RestController
@RequestMapping({"/provincia", "/api/tesoreria/core/provincia"})
@RequiredArgsConstructor
public class ProvinciaController {

    private final ProvinciaService service;
    private final ProvinciaDtoMapper mapper;

    @RequierePermiso(value = "sistema.catalogos.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<ProvinciaResponse> add(@RequestBody ProvinciaRequest request) {
        return ResponseEntity.ok(mapper.toResponse(service.add(mapper.toDomain(request))));
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/facultad/{facultadId}")
    public ResponseEntity<List<ProvinciaResponse>> findAllByFacultadId(@PathVariable Integer facultadId) {
        return ResponseEntity.ok(service.findAllByFacultadId(facultadId).stream()
                .map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/{uniqueId}")
    public ResponseEntity<ProvinciaResponse> findByUnicoId(@PathVariable Long uniqueId) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.findByUniqueId(uniqueId)));
        } catch (ProvinciaException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/unique/{facultadId}/{provinciaId}")
    public ResponseEntity<ProvinciaResponse> findByUnique(@PathVariable Integer facultadId,
                                                          @PathVariable Integer provinciaId) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.findByUnique(facultadId, provinciaId)));
        } catch (ProvinciaException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    // Se conserva el @RequestParam preexistente del contrato legacy.
    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/nombre/{facultadId}")
    public ResponseEntity<ProvinciaResponse> findByNombre(@PathVariable Integer facultadId,
                                                          @RequestParam("nombre") String nombre) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.findByNombre(facultadId, nombre)));
        } catch (ProvinciaException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/last/{facultadId}")
    public ResponseEntity<ProvinciaResponse> findLastByFacultadId(@PathVariable Integer facultadId) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.findLastByFacultadId(facultadId)));
        } catch (ProvinciaException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}
