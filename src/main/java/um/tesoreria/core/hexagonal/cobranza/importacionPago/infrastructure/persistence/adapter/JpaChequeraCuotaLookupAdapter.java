package um.tesoreria.core.hexagonal.cobranza.importacionPago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByUniqueUseCase;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.ports.out.ChequeraCuotaLookupPort;

@Component
@RequiredArgsConstructor
public class JpaChequeraCuotaLookupAdapter implements ChequeraCuotaLookupPort {

    private final GetChequeraCuotaByUniqueUseCase getChequeraCuotaByUniqueUseCase;

    @Override
    public Long findChequeraCuotaIdByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                            Integer productoId, Integer alternativaId, Integer cuotaId) {
        var found = getChequeraCuotaByUniqueUseCase.getChequeraCuotaByUnique(
                facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId);
        return found.map(cuota -> cuota.getChequeraCuotaId()).orElse(null);
    }
}
