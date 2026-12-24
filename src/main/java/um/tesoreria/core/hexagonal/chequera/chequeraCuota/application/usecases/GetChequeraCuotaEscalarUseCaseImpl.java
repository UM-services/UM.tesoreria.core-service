package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaEscalarUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetChequeraCuotaEscalarUseCaseImpl implements GetChequeraCuotaEscalarUseCase {

    private final ChequeraCuotaRepository repository;

    @Override
    public Optional<ChequeraCuota> getById(Long chequeraCuotaId) {
        return repository.findByChequeraCuotaIdEscalar(chequeraCuotaId);
    }

    @Override
    public List<ChequeraCuota> getByIds(List<Long> chequeraCuotaIds) {
        if (chequeraCuotaIds == null || chequeraCuotaIds.isEmpty()) {
            return List.of();
        }
        return repository.findAllByIdEscalar(chequeraCuotaIds);
    }
}
