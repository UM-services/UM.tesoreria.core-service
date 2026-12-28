package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.model.LectivoAlternativa;
import java.util.List;

public interface GetLectivoAlternativaByFacultadLectivoTipoUseCase {
    List<LectivoAlternativa> getLectivoAlternativaByFacultadLectivoTipo(Integer facultadId, Integer lectivoId, Integer tipoChequeraId);
}
