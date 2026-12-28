package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.model.LectivoAlternativa;
import java.util.Optional;

public interface GetLectivoAlternativaByUniqueUseCase {
    Optional<LectivoAlternativa> getLectivoAlternativaByUnique(Integer facultadId, Integer lectivoId, Integer tipoChequeraId, Integer productoId, Integer alternativaId);
}
