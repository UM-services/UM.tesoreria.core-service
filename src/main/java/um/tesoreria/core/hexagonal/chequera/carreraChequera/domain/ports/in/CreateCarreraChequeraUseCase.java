package um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.model.CarreraChequera;

public interface CreateCarreraChequeraUseCase {
    CarreraChequera createCarreraChequera(CarreraChequera carreraChequera);
}
