package um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.model.CarreraChequera;
import java.util.List;

public interface GetCarreraChequeraByCursoUseCase {
    List<CarreraChequera> getCarreraChequeraByCurso(Integer facultadId, Integer lectivoId, Integer geograficaId, Integer claseChequeraId, Integer curso);
}
