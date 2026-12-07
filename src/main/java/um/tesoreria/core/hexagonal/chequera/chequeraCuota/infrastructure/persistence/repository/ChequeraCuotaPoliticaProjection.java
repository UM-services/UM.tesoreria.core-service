package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Proyección liviana para la P.A. masiva: sólo campos escalares de la cuota, sin las asociaciones
 * EAGER (persona, domicilio, facultad, etc.) que se usan en las pantallas.
 */
public interface ChequeraCuotaPoliticaProjection {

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

    Integer getArancelTipoId();

    OffsetDateTime getVencimiento1();

    BigDecimal getImporte1();

    BigDecimal getImporte1Original();

    OffsetDateTime getVencimiento2();

    BigDecimal getImporte2();

    BigDecimal getImporte2Original();

    OffsetDateTime getVencimiento3();

    BigDecimal getImporte3();

    BigDecimal getImporte3Original();

    String getCodigoBarras();

    String getI2Of5();

    Byte getPagado();

    Byte getBaja();

    Byte getManual();

    Byte getCompensada();

    Integer getTramoId();
}
