package um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import um.tesoreria.core.hexagonal.dependencias.facultad.application.exception.FacultadException;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.web.dto.FacultadResponse;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.web.mapper.FacultadDtoMapper;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivo;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivoSede;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadPersona;
import um.tesoreria.core.hexagonal.dependencias.facultad.application.service.FacultadService;

@RestController
@RequestMapping({"/facultad", "/api/tesoreria/core/facultad"})
@RequiredArgsConstructor
public class FacultadController {

    private final FacultadService service;
    private final FacultadDtoMapper mapper;

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<FacultadResponse>> findAll() {
        List<FacultadResponse> responses = service.findAll().stream()
                .map(mapper::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/facultades")
    public ResponseEntity<List<FacultadResponse>> findFacultades() {
        List<FacultadResponse> responses = service.findFacultades().stream()
                .map(mapper::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/con-responsable-academica")
    public ResponseEntity<List<FacultadResponse>> findFacultadesConResponsableAcademica() {
        List<FacultadResponse> responses = service.findFacultadesConResponsableAcademica().stream()
                .map(mapper::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/{facultadId}")
    public ResponseEntity<FacultadResponse> findByFacultadId(@PathVariable Integer facultadId) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.findByFacultadId(facultadId)));
        } catch (FacultadException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // Legacy View Endpoints
    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/lectivo/{lectivoId}")
    public ResponseEntity<List<FacultadLectivo>> findAllByLectivoId(@PathVariable Integer lectivoId) {
        return ResponseEntity.ok(service.findAllByLectivoId(lectivoId));
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/bypersona/{personaId}/{documentoId}/{lectivoId}")
    public ResponseEntity<List<FacultadPersona>> findAllByPersona(
            @PathVariable BigDecimal personaId, @PathVariable Integer documentoId, @PathVariable Integer lectivoId) {
        return ResponseEntity.ok(service.findAllByPersona(personaId, documentoId, lectivoId));
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/disenho/{lectivoId}/{geograficaId}")
    public ResponseEntity<List<FacultadLectivoSede>> findAllByDisenho(
            @PathVariable Integer lectivoId, @PathVariable Integer geograficaId) {
        return ResponseEntity.ok(service.findAllByDisenho(lectivoId, geograficaId));
    }
}
