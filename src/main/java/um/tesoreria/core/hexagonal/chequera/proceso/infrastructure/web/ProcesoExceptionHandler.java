package um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import um.tesoreria.core.hexagonal.chequera.proceso.application.exception.ProcesoException;
import um.tesoreria.core.hexagonal.chequera.proceso.application.service.ProcesoChequeraService;
import um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.web.dto.ProcesoErrorResponse;

/** Errores de negocio del proceso encadenado con el código como parte del contrato. */
@RestControllerAdvice(basePackages = "um.tesoreria.core.hexagonal.chequera.proceso")
public class ProcesoExceptionHandler {

    @ExceptionHandler(ProcesoException.class)
    public ResponseEntity<ProcesoErrorResponse> handle(ProcesoException exception) {
        return ResponseEntity.status(status(exception.getCodigo()))
                .body(new ProcesoErrorResponse(exception.getCodigo(), exception.getMessage()));
    }

    private HttpStatus status(String codigo) {
        return switch (codigo) {
            case ProcesoChequeraService.PROCESO_ALCANCE_EN_CURSO,
                 ProcesoChequeraService.PROCESO_NO_CANCELABLE,
                 ProcesoChequeraService.PROCESO_NO_REANUDABLE -> HttpStatus.CONFLICT;
            case ProcesoChequeraService.PROCESO_INEXISTENTE -> HttpStatus.NOT_FOUND;
            default -> HttpStatus.UNPROCESSABLE_ENTITY;
        };
    }
}
