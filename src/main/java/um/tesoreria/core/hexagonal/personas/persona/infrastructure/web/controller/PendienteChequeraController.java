package um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.configuration.security.RequierePermisoInterceptor;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PendienteChequeraService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PendienteChequera;

import java.util.List;

@RestController
@RequestMapping("/api/tesoreria/core/persona/pendientes")
@RequiredArgsConstructor
public class PendienteChequeraController {

    private final PendienteChequeraService service;
    private final SedeAccessValidator sedeAccessValidator;

    @GetMapping("/grado/{facultadId}/{lectivoId}/{geograficaId}/{curso}")
    @RequierePermiso("chequeras.pendientes.grado")
    public ResponseEntity<List<PendienteChequera>> grado(@PathVariable Integer facultadId,
                                                         @PathVariable Integer lectivoId,
                                                         @PathVariable Integer geograficaId,
                                                         @PathVariable Integer curso,
                                                         @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER,
                                                                 required = false) Long userId) {
        sedeAccessValidator.validarGeografica(userId, geograficaId);
        return ResponseEntity.ok(service.grado(facultadId, lectivoId, geograficaId, curso));
    }

    @GetMapping("/preuniversitario/{facultadId}/{lectivoId}/{geograficaId}")
    @RequierePermiso("chequeras.pendientes.preuniversitario")
    public ResponseEntity<List<PendienteChequera>> preuniversitario(@PathVariable Integer facultadId,
                                                                    @PathVariable Integer lectivoId,
                                                                    @PathVariable Integer geograficaId,
                                                                    @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER,
                                                                            required = false) Long userId) {
        sedeAccessValidator.validarGeografica(userId, geograficaId);
        return ResponseEntity.ok(service.preuniversitario(facultadId, lectivoId, geograficaId));
    }

}
