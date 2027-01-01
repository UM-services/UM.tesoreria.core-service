package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.configuration.security.RequierePermisoInterceptor;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ChequeraReemplazoException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ChequeraSerieReemplazoNoEncontradaException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ChequeraYaReemplazadaException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ReemplazoInvalidoException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.service.ChequeraReemplazoService;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.web.dto.ChequeraReemplazadaResponse;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.web.dto.ReemplazoChequeraRequest;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraSerieReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ReemplazoChequeraSolicitud;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/tesoreria/core/chequera/reemplazo")
@RequiredArgsConstructor
public class ChequeraReemplazoController {

    private final ChequeraReemplazoService service;
    private final SedeAccessValidator sedeAccessValidator;

    @PostMapping
    @RequierePermiso(value = "chequeras.reemplazo.ejecutar", permitirServicio = true)
    public ResponseEntity<Void> reemplazar(@Valid @RequestBody ReemplazoChequeraRequest request,
                                           @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER,
                                                   required = false) Long userId) {
        try {
            sedeAccessValidator.validarChequera(userId, request.getFacultadId(), request.getTipoChequeraId(),
                    request.getChequeraSerieId());
            sedeAccessValidator.validarChequera(userId, request.getFacultadIdNueva(),
                    request.getTipoChequeraIdNueva(), request.getChequeraSerieIdNueva());
            service.reemplazar(toSolicitud(request));
            return ResponseEntity.noContent().build();
        } catch (ChequeraYaReemplazadaException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (ReemplazoInvalidoException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (ChequeraSerieReemplazoNoEncontradaException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @PostMapping("/deshacer/{chequeraReemplazoId}")
    @RequierePermiso(value = "chequeras.reemplazo.deshacer", permitirServicio = true)
    public ResponseEntity<Void> deshacer(@PathVariable Long chequeraReemplazoId,
                                         @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER,
                                                 required = false) Long userId) {
        try {
            ChequeraSerieReemplazo reemplazo = service.findReemplazo(chequeraReemplazoId);
            sedeAccessValidator.validarChequera(userId, reemplazo.getFacultadId(),
                    reemplazo.getTipoChequeraId(), reemplazo.getChequeraSerieId());
            service.deshacer(chequeraReemplazoId);
            return ResponseEntity.noContent().build();
        } catch (ChequeraReemplazoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (ChequeraSerieReemplazoNoEncontradaException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @GetMapping("/reemplazadas/{personaId}/{documentoId}/{lectivoId}")
    @RequierePermiso(value = "chequeras.reemplazo.consultar", permitirServicio = true)
    public ResponseEntity<List<ChequeraReemplazadaResponse>> reemplazadas(@PathVariable BigDecimal personaId,
                                                                         @PathVariable Integer documentoId,
                                                                         @PathVariable Integer lectivoId) {
        return ResponseEntity.ok(service.reemplazadas(personaId, documentoId, lectivoId).stream()
                .map(this::toResponse)
                .toList());
    }

    private ReemplazoChequeraSolicitud toSolicitud(ReemplazoChequeraRequest request) {
        return new ReemplazoChequeraSolicitud(request.getFacultadId(), request.getTipoChequeraId(),
                request.getChequeraSerieId(), request.getFacultadIdNueva(), request.getTipoChequeraIdNueva(),
                request.getChequeraSerieIdNueva());
    }

    private ChequeraReemplazadaResponse toResponse(ChequeraSerieReemplazo reemplazo) {
        return ChequeraReemplazadaResponse.builder()
                .chequeraReemplazoId(reemplazo.getChequeraReemplazoId())
                .facultadId(reemplazo.getFacultadId())
                .tipoChequeraId(reemplazo.getTipoChequeraId())
                .chequeraSerieId(reemplazo.getChequeraSerieId())
                .personaId(reemplazo.getPersonaId())
                .documentoId(reemplazo.getDocumentoId())
                .lectivoId(reemplazo.getLectivoId())
                .arancelTipoId(reemplazo.getArancelTipoId())
                .geograficaId(reemplazo.getGeograficaId())
                .fecha(reemplazo.getFecha())
                .build();
    }

}
