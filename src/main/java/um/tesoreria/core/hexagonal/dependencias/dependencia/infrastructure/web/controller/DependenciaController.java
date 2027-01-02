/**
 *
 */
package um.tesoreria.core.hexagonal.dependencias.dependencia.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import java.util.List;

import lombok.RequiredArgsConstructor;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import um.tesoreria.core.hexagonal.dependencias.dependencia.infrastructure.web.dto.DependenciaRequest;
import um.tesoreria.core.hexagonal.dependencias.dependencia.infrastructure.web.dto.DependenciaResponse;
import um.tesoreria.core.hexagonal.dependencias.dependencia.infrastructure.web.mapper.DependenciaDtoMapper;
import um.tesoreria.core.hexagonal.dependencias.dependencia.domain.model.Dependencia;
import um.tesoreria.core.hexagonal.dependencias.dependencia.application.service.DependenciaService;

/**
 * @author daniel
 */
@RestController
@RequiredArgsConstructor
@RequestMapping({"/dependencia", "/api/tesoreria/core/dependencia"})
public class DependenciaController {

    private final DependenciaService service;
    private final DependenciaDtoMapper mapper;

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<DependenciaResponse>> findAll() {
        List<DependenciaResponse> responses = service.findAll().stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/{dependenciaId}")
    public ResponseEntity<DependenciaResponse> findByDependenciaId(@PathVariable Integer dependenciaId) {
        Dependencia domain = service.findByDependenciaId(dependenciaId);
        return ResponseEntity.ok(mapper.toResponse(domain));
    }

    @RequierePermiso(value = "sistema.catalogos.administrar", permitirServicio = true)
    @PutMapping("/{dependenciaId}")
    public ResponseEntity<DependenciaResponse> update(@PathVariable Integer dependenciaId, @RequestBody DependenciaRequest request) {
        Dependencia domain = mapper.toDomain(request);
        Dependencia updated = service.update(dependenciaId, domain);
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

}
