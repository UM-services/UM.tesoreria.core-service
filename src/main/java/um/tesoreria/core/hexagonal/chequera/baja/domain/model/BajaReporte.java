package um.tesoreria.core.hexagonal.chequera.baja.domain.model;

import java.time.OffsetDateTime;

public record BajaReporte(Long chequeraId, OffsetDateTime fecha, String observaciones, Byte egresado) {
}
