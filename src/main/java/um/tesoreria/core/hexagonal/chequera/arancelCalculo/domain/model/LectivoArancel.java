package um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model;

import java.time.OffsetDateTime;

public record LectivoArancel(Integer lectivoId, OffsetDateTime fechaInicio) {
}
