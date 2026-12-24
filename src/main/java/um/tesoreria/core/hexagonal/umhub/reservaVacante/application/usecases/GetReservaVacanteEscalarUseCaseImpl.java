package um.tesoreria.core.hexagonal.umhub.reservaVacante.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.in.GetReservaVacanteEscalarUseCase;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacanteRepository;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetReservaVacanteEscalarUseCaseImpl implements GetReservaVacanteEscalarUseCase {

    private final ReservaVacanteRepository repository;

    @Override
    public Optional<ReservaVacante> getById(UUID reservaVacanteId) {
        return repository.findByReservaVacanteId(reservaVacanteId);
    }

}
