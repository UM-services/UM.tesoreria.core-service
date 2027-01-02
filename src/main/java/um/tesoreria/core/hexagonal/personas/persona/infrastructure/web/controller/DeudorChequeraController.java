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
import um.tesoreria.core.hexagonal.personas.persona.application.service.DeudorChequeraService;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DeudorChequeraResponse;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.mapper.PersonaDtoMapper;

import java.util.List;

@RestController
@RequestMapping("/api/tesoreria/core/persona/deudores")
@RequiredArgsConstructor
public class DeudorChequeraController {

    private final DeudorChequeraService service;
    private final PersonaDtoMapper dtoMapper;
    private final SedeAccessValidator sedeAccessValidator;

    @GetMapping("/detalle/{facultadId}/{lectivoId}/{geograficaId}/{cuotas}/tipo/{tipoChequeraId}")
    @RequierePermiso(value = "chequeras.consultas.deudores", permitirServicio = true)
    public ResponseEntity<List<DeudorChequeraResponse>> detalle(@PathVariable Integer facultadId,
                                                                @PathVariable Integer lectivoId,
                                                                @PathVariable Integer geograficaId,
                                                                @PathVariable Integer cuotas,
                                                                @PathVariable Integer tipoChequeraId,
                                                                @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER,
                                                                        required = false) Long userId) {
        sedeAccessValidator.validarGeografica(userId, geograficaId);
        return ResponseEntity.ok(service.detalle(facultadId, lectivoId, geograficaId, cuotas, tipoChequeraId)
                .stream().map(dtoMapper::toDeudorChequeraResponse).toList());
    }

}
