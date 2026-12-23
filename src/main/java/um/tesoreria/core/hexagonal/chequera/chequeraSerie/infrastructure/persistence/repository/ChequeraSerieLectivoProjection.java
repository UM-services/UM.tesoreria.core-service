package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

public interface ChequeraSerieLectivoProjection {
    Integer getFacultadId();
    Integer getTipoChequeraId();
    Long getChequeraSerieId();
    Integer getLectivoId();
}
