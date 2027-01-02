package um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.application.exception.PersonaSuspendidoException;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.ports.in.PersonaSuspendidoUseCase;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.web.dto.PersonaSuspendidoRequest;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.web.dto.PersonaSuspendidoResponse;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.web.mapper.PersonaSuspendidoDtoMapper;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping({"/personaSuspendido", "/api/tesoreria/core/personaSuspendido"})
@RequiredArgsConstructor
public class PersonaSuspendidoController {

    private final PersonaSuspendidoUseCase service;
    private final PersonaSuspendidoDtoMapper mapper;

    @RequierePermiso(value = "personas.consultar", permitirServicio = true)
    @GetMapping("/sede/{facultadId}/{geograficaId}")
    public ResponseEntity<List<PersonaSuspendidoResponse>> findAllBySede(@PathVariable Integer facultadId,
                                                                         @PathVariable Integer geograficaId) {
        return ResponseEntity.ok(service.findAllBySede(facultadId, geograficaId).stream()
                .map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "personas.consultar", permitirServicio = true)
    @GetMapping("/{personaSuspendidoId}")
    public ResponseEntity<PersonaSuspendidoResponse> findByPersonaSuspendidoId(
            @PathVariable Long personaSuspendidoId) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.findByPersonaSuspendidoId(personaSuspendidoId)));
        } catch (PersonaSuspendidoException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "personas.consultar", permitirServicio = true)
    @GetMapping("/unique/{personaId}/{documentoId}")
    public ResponseEntity<PersonaSuspendidoResponse> findByUnique(@PathVariable BigDecimal personaId,
                                                                  @PathVariable Integer documentoId) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.findByUnique(personaId, documentoId)));
        } catch (PersonaSuspendidoException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "personas.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<PersonaSuspendidoResponse> add(@RequestBody PersonaSuspendidoRequest personaSuspendido) {
        return ResponseEntity.ok(mapper.toResponse(service.add(mapper.toDomain(personaSuspendido))));
    }

    @RequierePermiso(value = "personas.administrar", permitirServicio = true)
    @DeleteMapping("/{personaSuspendidoId}")
    public ResponseEntity<Void> delete(@PathVariable Long personaSuspendidoId) {
        service.delete(personaSuspendidoId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
