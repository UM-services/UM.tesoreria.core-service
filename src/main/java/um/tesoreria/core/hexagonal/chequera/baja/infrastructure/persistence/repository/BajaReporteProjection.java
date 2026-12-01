package um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.repository;

import java.time.OffsetDateTime;

/**
 * Proyección plana de bajas para los reportes: evita cargar las asociaciones
 * EAGER de {@code BajaEntity}.
 */
public interface BajaReporteProjection {

    Long getChequeraId();

    OffsetDateTime getFecha();

    String getObservaciones();

    Byte getEgresado();

}
