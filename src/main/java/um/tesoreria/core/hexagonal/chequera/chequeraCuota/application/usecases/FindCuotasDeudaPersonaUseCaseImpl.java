package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeudaPersona;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindCuotasDeudaPersonaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FindCuotasDeudaPersonaUseCaseImpl implements FindCuotasDeudaPersonaUseCase {

    private final ChequeraCuotaRepository repository;

    @Override
    public List<ChequeraCuotaDeudaPersona> findByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(
            Integer facultadId, Integer tipoChequeraId, List<Long> chequeraSerieIds) {
        return repository.findCuotasDeudaPersonaByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(
                facultadId, tipoChequeraId, chequeraSerieIds);
    }
}
