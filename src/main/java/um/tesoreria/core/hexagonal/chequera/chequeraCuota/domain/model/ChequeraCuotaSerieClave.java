package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model;

public record ChequeraCuotaSerieClave(Long chequeraId, Integer facultadId, Integer tipoChequeraId,
                                      Long chequeraSerieId) {

    public ChequeraCuotaSerieClave(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        this(null, facultadId, tipoChequeraId, chequeraSerieId);
    }
}
