package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Expone en el cuerpo el motivo de los rechazos de la cuota (por ejemplo, al recalcular un código
 * de barras con vencimientos incoherentes o al guardar una edición inválida), que es lo que muestra
 * el frontend.
 */
@RestControllerAdvice(basePackages = "um.tesoreria.core.hexagonal.chequera.chequeraCuota")
public class ChequeraCuotaExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handle(ResponseStatusException exception) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", exception.getStatusCode().value());
        body.put("message", exception.getReason() != null ? exception.getReason() : exception.getMessage());
        return ResponseEntity.status(exception.getStatusCode()).body(body);
    }

}
