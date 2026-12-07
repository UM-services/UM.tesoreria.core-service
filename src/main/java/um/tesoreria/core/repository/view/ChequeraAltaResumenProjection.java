package um.tesoreria.core.repository.view;

import java.math.BigDecimal;

/**
 * Proyección liviana de {@code vw_chequera_alta} para armar el padrón de una corrida de P.A.
 * Evita cargar las asociaciones EAGER de la entidad completa.
 */
public interface ChequeraAltaResumenProjection {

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
