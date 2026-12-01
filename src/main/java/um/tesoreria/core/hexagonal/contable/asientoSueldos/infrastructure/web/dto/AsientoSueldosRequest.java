package um.tesoreria.core.hexagonal.contable.asientoSueldos.infrastructure.web.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record AsientoSueldosRequest(
        OffsetDateTime fecha,
        Integer numero,
        String vinculo,
        String concepto,
        List<AsientoSueldosLineaRequest> lineas) {
}
