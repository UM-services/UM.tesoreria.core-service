package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

import java.time.OffsetDateTime;

/** Datos reducidos de una baja vigente. */
public record BajaEmision(OffsetDateTime fecha, String observaciones) {
}
