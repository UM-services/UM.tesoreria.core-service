package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.repository;

/** Proyección mínima de un pago para saber si una cuota ya tiene movimientos. */
public interface ChequeraPagoCuotaKeyProjection {

    Integer getFacultadId();

    Integer getTipoChequeraId();

    Long getChequeraSerieId();

    Integer getProductoId();

    Integer getAlternativaId();

    Integer getCuotaId();
}
