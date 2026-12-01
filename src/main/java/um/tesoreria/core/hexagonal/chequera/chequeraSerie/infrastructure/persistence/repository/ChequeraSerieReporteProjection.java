package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Proyección plana de chequera para los reportes de carrera/curso/bajas.
 */
public interface ChequeraSerieReporteProjection {

    Long getChequeraId();

    Integer getFacultadId();

    Integer getTipoChequeraId();

    Long getChequeraSerieId();

    BigDecimal getPersonaId();

    Integer getDocumentoId();

    Integer getLectivoId();

    Integer getCursoId();

    Integer getGeograficaId();

    Integer getAlternativaId();

    Integer getCuotasPagadas();

    Byte getAlgoPagado();

    Byte getAsentado();

    OffsetDateTime getFecha();

}
