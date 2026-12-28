package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import java.math.BigDecimal;

public interface ChequeraSerieAltaResumenProjection {
    Long getChequeraId();
    BigDecimal getPersonaId();
    Integer getDocumentoId();
    Integer getFacultadId();
    Integer getTipoChequeraId();
    Long getChequeraSerieId();
    Integer getAlternativaId();
    Integer getLectivoId();
    Integer getGeograficaId();
}
