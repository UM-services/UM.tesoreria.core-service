package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.infrastructure.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.exception.CodigosBarrasInconsistentesException;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.InconsistenciaGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.infrastructure.web.mapper.GeneracionArchivoDtoMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Expone el motivo de los rechazos de generación (por ejemplo, códigos de barras inconsistentes)
 * en el cuerpo de la respuesta, que es lo que muestra el frontend. Los bloqueos por código de
 * barras agregan la lista completa de boletas afectadas con sus datos identificatorios.
 */
@RestControllerAdvice(basePackages = "um.tesoreria.core.hexagonal.cobranza.generacionArchivo")
public class GeneracionArchivoExceptionHandler {

    /** Tope de inconsistencias incluidas en el cuerpo para no saturar la respuesta. */
    static final int MAX_INCONSISTENCIAS = 500;

    /**
     * El mapper no tiene dependencias; se instancia para que el advice no rompa contextos
     * {@code @WebMvcTest} de otros slices que sólo lo detectan como bean de consejo.
     */
    private final GeneracionArchivoDtoMapper mapper = new GeneracionArchivoDtoMapper();

    @ExceptionHandler(CodigosBarrasInconsistentesException.class)
    public ResponseEntity<Map<String, Object>> handle(CodigosBarrasInconsistentesException exception) {
        List<InconsistenciaGeneracion> todas = exception.getInconsistencias();
        List<InconsistenciaGeneracion> visibles = todas.size() > MAX_INCONSISTENCIAS
                ? todas.subList(0, MAX_INCONSISTENCIAS) : todas;
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.UNPROCESSABLE_ENTITY.value());
        body.put("message", exception.getMessage());
        body.put("total", todas.size());
        body.put("truncado", todas.size() > visibles.size());
        body.put("inconsistencias", visibles.stream().map(mapper::toResponse).toList());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(body);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handle(ResponseStatusException exception) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", exception.getStatusCode().value());
        body.put("message", exception.getReason() != null ? exception.getReason() : exception.getMessage());
        return ResponseEntity.status(exception.getStatusCode()).body(body);
    }

}
