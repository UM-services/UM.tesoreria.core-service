package um.tesoreria.core.hexagonal.chequera.carreraChequera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.in.UpdateCarreraChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.out.CarreraChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.model.CarreraChequera;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UpdateCarreraChequeraUseCaseImpl implements UpdateCarreraChequeraUseCase {
    private final CarreraChequeraRepository repository;

    @Override
    public Optional<CarreraChequera> updateCarreraChequera(CarreraChequera carreraChequera, Long carreraChequeraId) {
        return repository.findByCarreraChequeraId(carreraChequeraId).map(existing -> {
            CarreraChequera updated = CarreraChequera.builder()
                    .carreraChequeraId(carreraChequeraId)
                    .facultadId(carreraChequera.getFacultadId())
                    .lectivoId(carreraChequera.getLectivoId())
                    .planId(carreraChequera.getPlanId())
                    .carreraId(carreraChequera.getCarreraId())
                    .claseChequeraId(carreraChequera.getClaseChequeraId())
                    .curso(carreraChequera.getCurso())
                    .geograficaId(carreraChequera.getGeograficaId())
                    .tipoChequeraId(carreraChequera.getTipoChequeraId())
                    .build();
            return repository.save(updated);
        });
    }
}
