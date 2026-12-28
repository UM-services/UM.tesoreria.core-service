package um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.ports.out;

public interface ChequeraCuotaLookupPort {
    Long findChequeraCuotaIdByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                     Integer productoId, Integer alternativaId, Integer cuotaId);
}
