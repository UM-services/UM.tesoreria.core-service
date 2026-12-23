package um.tesoreria.core.hexagonal.consultas.domain.model;

import java.time.OffsetDateTime;

public record BajaReporteConsulta(Long chequeraId, OffsetDateTime fecha, String observaciones, Byte egresado) {
}
