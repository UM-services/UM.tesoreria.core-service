package um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model;

import java.time.OffsetDateTime;

public record PlanFacultadData(Integer facultadId, Integer planId, Long uniqueId, String nombre,
                               OffsetDateTime fecha, byte publicar, Integer semanas) {
}
