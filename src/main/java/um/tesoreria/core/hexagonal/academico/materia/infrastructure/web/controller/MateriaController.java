package um.tesoreria.core.hexagonal.academico.materia.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.academico.materia.application.service.MateriaService;
import um.tesoreria.core.hexagonal.academico.materia.infrastructure.web.dto.MateriaResponse;
import um.tesoreria.core.hexagonal.academico.materia.infrastructure.web.mapper.MateriaDtoMapper;

import java.util.List;

@RestController
@RequestMapping({"/materia", "/api/tesoreria/core/materia"})
@RequiredArgsConstructor
public class MateriaController {

    private final MateriaService service;
    private final MateriaDtoMapper mapper;

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<MateriaResponse>> findAll() {
        return ResponseEntity.ok(service.findAll().stream().map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping({"/facultad/{facultadId}", "/{facultadId}"})
    public ResponseEntity<List<MateriaResponse>> findAllByFacultadId(@PathVariable Integer facultadId) {
        return ResponseEntity.ok(service.findAllByFacultadId(facultadId).stream().map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/unique/{facultadId}/{planId}/{materiaId}")
    public ResponseEntity<MateriaResponse> findByUnique(@PathVariable Integer facultadId,
                                                        @PathVariable Integer planId,
                                                        @PathVariable String materiaId) {
        return ResponseEntity.ok(mapper.toResponse(service.findByUnique(facultadId, planId, materiaId)));
    }
}
