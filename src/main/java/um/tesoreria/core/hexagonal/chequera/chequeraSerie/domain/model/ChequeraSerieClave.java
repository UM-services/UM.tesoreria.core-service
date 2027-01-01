package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model;

public record ChequeraSerieClave(Long chequeraId, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {

    public ChequeraSerieClave(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        this(null, facultadId, tipoChequeraId, chequeraSerieId);
    }
}
