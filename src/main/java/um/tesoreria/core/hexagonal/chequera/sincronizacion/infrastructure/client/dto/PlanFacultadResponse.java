package um.tesoreria.core.hexagonal.chequera.sincronizacion.infrastructure.client.dto;

import java.time.OffsetDateTime;

public record PlanFacultadResponse(Integer facultadId, Integer planId, Long uniqueId, String nombre,
                                   OffsetDateTime fecha, byte publicar, Integer semanas) {
}
