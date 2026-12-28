package um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.model.CarreraChequera;
import java.util.Optional;

public interface UpdateCarreraChequeraUseCase {
    Optional<CarreraChequera> updateCarreraChequera(CarreraChequera carreraChequera, Long carreraChequeraId);
}
