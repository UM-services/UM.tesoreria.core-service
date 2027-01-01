package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model;

public record ChequeraSerieLectivo(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                   Integer lectivoId) {
}
