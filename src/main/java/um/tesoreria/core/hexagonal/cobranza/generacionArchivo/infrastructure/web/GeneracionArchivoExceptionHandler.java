package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.infrastructure.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Expone el motivo de los rechazos de generación (por ejemplo, códigos de barras inconsistentes)
 * en el cuerpo de la respuesta, que es lo que muestra el frontend.
 */
@RestControllerAdvice(basePackages = "um.tesoreria.core.hexagonal.cobranza.generacionArchivo")
public class GeneracionArchivoExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handle(ResponseStatusException exception) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", exception.getStatusCode().value());
        body.put("message", exception.getReason() != null ? exception.getReason() : exception.getMessage());
        return ResponseEntity.status(exception.getStatusCode()).body(body);
    }

}
