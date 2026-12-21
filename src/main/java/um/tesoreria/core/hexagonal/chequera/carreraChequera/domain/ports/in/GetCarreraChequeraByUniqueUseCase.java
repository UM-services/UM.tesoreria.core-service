package um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.model.CarreraChequera;
import java.util.Optional;

public interface GetCarreraChequeraByUniqueUseCase {
    Optional<CarreraChequera> getCarreraChequeraByUnique(Integer facultadId, Integer lectivoId, Integer planId, Integer carreraId, Integer claseChequeraId, Integer curso, Integer geograficaId);
}
