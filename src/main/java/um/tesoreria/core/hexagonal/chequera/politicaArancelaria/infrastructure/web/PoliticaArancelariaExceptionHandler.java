package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.exception.PoliticaArancelariaException;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.controller.PoliticaArancelariaMasivaController;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto.PoliticaArancelariaErrorResponse;

@RestControllerAdvice(assignableTypes = PoliticaArancelariaMasivaController.class)
public class PoliticaArancelariaExceptionHandler {

    @ExceptionHandler(PoliticaArancelariaException.class)
    public ResponseEntity<PoliticaArancelariaErrorResponse> negocio(PoliticaArancelariaException e) {
        HttpStatus status = switch (e.getCodigo()) {
            case PoliticaArancelariaException.CORRIDA_EN_CURSO -> HttpStatus.CONFLICT;
            case PoliticaArancelariaException.JOB_INEXISTENTE -> HttpStatus.NOT_FOUND;
            default -> HttpStatus.UNPROCESSABLE_ENTITY;
        };
        return ResponseEntity.status(status)
                .body(new PoliticaArancelariaErrorResponse(status.value() + " " + status.getReasonPhrase(),
                        e.getCodigo(), e.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<PoliticaArancelariaErrorResponse> invalido(IllegalArgumentException e) {
        return ResponseEntity.badRequest()
                .body(new PoliticaArancelariaErrorResponse("400 Bad Request", "VALIDACION", e.getMessage()));
    }
}
