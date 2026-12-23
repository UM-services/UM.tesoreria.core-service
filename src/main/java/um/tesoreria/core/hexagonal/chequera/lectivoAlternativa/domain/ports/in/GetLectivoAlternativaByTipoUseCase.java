package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.model.LectivoAlternativa;
import java.util.List;

public interface GetLectivoAlternativaByTipoUseCase {
    List<LectivoAlternativa> getLectivoAlternativaByTipo(Integer facultadId, Integer lectivoId, Integer tipoChequeraId, Integer alternativaId);
}
