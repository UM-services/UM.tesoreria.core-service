package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.model.LectivoAlternativa;
import java.util.List;
import java.util.Optional;

public interface LectivoAlternativaRepository {

    List<LectivoAlternativa> findAllByFacultadIdAndLectivoIdAndTipoChequeraIdAndAlternativaId(Integer facultadId,
            Integer lectivoId, Integer tipoChequeraId, Integer alternativaId);
    List<LectivoAlternativa> findAllByFacultadIdAndLectivoIdAndTipoChequeraId(Integer facultadId, Integer lectivoId,
            Integer tipoChequeraId);
    Optional<LectivoAlternativa> findByFacultadIdAndLectivoIdAndTipoChequeraIdAndProductoIdAndAlternativaId(
            Integer facultadId, Integer lectivoId, Integer tipoChequeraId, Integer productoId, Integer alternativaId);

}
