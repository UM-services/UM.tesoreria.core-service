package um.tesoreria.core.hexagonal.academico.carrera.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.academico.carrera.application.exception.CarreraException;
import um.tesoreria.core.hexagonal.academico.carrera.application.service.CarreraService;
import um.tesoreria.core.hexagonal.academico.carrera.infrastructure.web.dto.CarreraResponse;
import um.tesoreria.core.hexagonal.academico.carrera.infrastructure.web.mapper.CarreraDtoMapper;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/carrera", "/api/tesoreria/core/carrera"})
@RequiredArgsConstructor
public class CarreraController {

    private final CarreraService service;
    private final CarreraDtoMapper dtoMapper;

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<CarreraResponse>> findAll() {
        return ResponseEntity.ok(service.findAll().stream().map(dtoMapper::toResponse).collect(Collectors.toList()));
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/facultad/{facultadId}")
    public ResponseEntity<List<CarreraResponse>> findAllByFacultadId(@PathVariable Integer facultadId) {
        return ResponseEntity.ok(service.findAllByFacultadId(facultadId).stream().map(dtoMapper::toResponse).collect(Collectors.toList()));
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/{uniqueId}")
    public ResponseEntity<CarreraResponse> findByUniqueId(@PathVariable Long uniqueId) {
        try {
            return ResponseEntity.ok(dtoMapper.toResponse(service.findByUniqueId(uniqueId)));
        } catch (CarreraException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/unique/{facultadId}/{planId}/{carreraId}")
    public ResponseEntity<CarreraResponse> findByFacultadIdAndPlanIdAndCarreraId(@PathVariable Integer facultadId,
            @PathVariable Integer planId, @PathVariable Integer carreraId) {
        try {
            return ResponseEntity.ok(dtoMapper.toResponse(service.findByFacultadIdAndPlanIdAndCarreraId(facultadId, planId, carreraId)));
        } catch (CarreraException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}
