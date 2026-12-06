package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Proyección de sólo lectura de {@code chequera_cuota} para evaluar inconsistencias sin cargar
 * las asociaciones EAGER de la entidad.
 */
public interface ChequeraCuotaInconsistenciaProjection {

    Long getChequeraCuotaId();

    Long getChequeraId();

    Integer getFacultadId();

    Integer getTipoChequeraId();

    Long getChequeraSerieId();

    Integer getProductoId();

    Integer getAlternativaId();

    Integer getCuotaId();

    Integer getMes();

    Integer getAnho();

    OffsetDateTime getVencimiento1();

    OffsetDateTime getVencimiento2();

    OffsetDateTime getVencimiento3();

    BigDecimal getImporte1();

    BigDecimal getImporte2();

    BigDecimal getImporte3();

    BigDecimal getImporte1Original();

    BigDecimal getImporte2Original();

    BigDecimal getImporte3Original();

    String getCodigoBarras();

}
