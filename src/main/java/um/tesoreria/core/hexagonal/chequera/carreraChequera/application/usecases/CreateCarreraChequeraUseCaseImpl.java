package um.tesoreria.core.hexagonal.chequera.carreraChequera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.in.CreateCarreraChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.out.CarreraChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.model.CarreraChequera;

@Component
@RequiredArgsConstructor
public class CreateCarreraChequeraUseCaseImpl implements CreateCarreraChequeraUseCase {
    private final CarreraChequeraRepository repository;

    @Override
    public CarreraChequera createCarreraChequera(CarreraChequera carreraChequera) {
        return repository.save(carreraChequera);
    }
}
