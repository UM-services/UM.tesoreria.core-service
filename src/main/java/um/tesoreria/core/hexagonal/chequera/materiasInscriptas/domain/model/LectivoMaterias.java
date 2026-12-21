package um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model;

import java.time.OffsetDateTime;

public record LectivoMaterias(Integer lectivoId, OffsetDateTime fechaInicio) {
}
