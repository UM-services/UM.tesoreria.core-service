package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetOneActivaImpagaPreviaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.CuotaActivaImpagaLookupPort;

import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class JpaCuotaActivaImpagaLookupAdapter implements CuotaActivaImpagaLookupPort {

    private final GetOneActivaImpagaPreviaUseCase getOneActivaImpagaPreviaUseCase;

    @Override
    public boolean existsActivaImpagaPrevia(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                            Integer alternativaId, OffsetDateTime fechaDesdePrimerVencimiento) {
        var cuota = getOneActivaImpagaPreviaUseCase.getOneActivaImpagaPrevia(
                facultadId, tipoChequeraId, chequeraSerieId, alternativaId, fechaDesdePrimerVencimiento);
        return cuota.filter(c -> c.getVencimiento1() != null
                && c.getVencimiento1().isBefore(fechaDesdePrimerVencimiento)).isPresent();
    }
}
