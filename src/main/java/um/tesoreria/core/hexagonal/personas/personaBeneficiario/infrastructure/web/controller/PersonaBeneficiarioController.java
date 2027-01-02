package um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.application.exception.PersonaBeneficiarioException;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.ports.in.PersonaBeneficiarioUseCase;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.web.dto.PersonaBeneficiarioRequest;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.web.dto.PersonaBeneficiarioResponse;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.web.mapper.PersonaBeneficiarioDtoMapper;

@RestController
@RequestMapping({"/personaBeneficiario", "/api/tesoreria/core/personaBeneficiario"})
@RequiredArgsConstructor
public class PersonaBeneficiarioController {

    private final PersonaBeneficiarioUseCase service;
    private final PersonaBeneficiarioDtoMapper mapper;

    @RequierePermiso(value = "personas.consultar", permitirServicio = true)
    @GetMapping("/{personaUniqueId}")
    public ResponseEntity<PersonaBeneficiarioResponse> findByPersonaUniqueId(@PathVariable Long personaUniqueId) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.findByPersonaUniqueId(personaUniqueId)));
        } catch (PersonaBeneficiarioException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "personas.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<PersonaBeneficiarioResponse> add(@RequestBody PersonaBeneficiarioRequest personaBeneficiario) {
        return ResponseEntity.ok(mapper.toResponse(service.add(mapper.toDomain(personaBeneficiario))));
    }

    @RequierePermiso(value = "personas.administrar", permitirServicio = true)
    @PutMapping("/{personaBeneficiarioId}")
    public ResponseEntity<PersonaBeneficiarioResponse> update(@RequestBody PersonaBeneficiarioRequest personaBeneficiario,
                                                              @PathVariable Long personaBeneficiarioId) {
        return ResponseEntity.ok(mapper.toResponse(
                service.update(mapper.toDomain(personaBeneficiario), personaBeneficiarioId)));
    }

    @RequierePermiso(value = "personas.administrar", permitirServicio = true)
    @DeleteMapping("/{personaUniqueId}")
    public ResponseEntity<Void> delete(@PathVariable Long personaUniqueId) {
        service.delete(personaUniqueId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
