package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import java.math.BigDecimal;

/**
 * Proyección de la chequera para el listado de deudores: sólo las columnas
 * necesarias, sin las asociaciones EAGER de la entidad.
 */
public interface ChequeraSerieDeudorProjection {

    Long getChequeraId();

    Integer getFacultadId();

    Integer getTipoChequeraId();

    Long getChequeraSerieId();

    BigDecimal getPersonaId();

    Integer getDocumentoId();

    Integer getLectivoId();

    Integer getGeograficaId();

    Integer getAlternativaId();

}
