package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import java.math.BigDecimal;

/** Proyección liviana de la serie para la P.A. masiva, sin asociaciones EAGER. */
public interface ChequeraSeriePoliticaProjection {

    Long getChequeraId();

    Integer getFacultadId();

    Integer getTipoChequeraId();

    Long getChequeraSerieId();

    Integer getLectivoId();

    Integer getArancelTipoId();

    Integer getAlternativaId();

    BigDecimal getBecaPorcentaje();
}
