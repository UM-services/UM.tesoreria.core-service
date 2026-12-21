package um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model;

import java.time.OffsetDateTime;

public record AsientoSueldosCabecera(
        Long asientoId,
        OffsetDateTime fecha,
        Integer orden,
        String vinculo,
        OffsetDateTime fechaContra,
        Integer ordenContra,
        Long trackId) {
}
