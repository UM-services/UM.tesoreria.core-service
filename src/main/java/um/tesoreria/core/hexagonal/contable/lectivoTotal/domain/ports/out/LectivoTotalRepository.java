package um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.model.LectivoTotal;

import java.util.List;
import java.util.Optional;

public interface LectivoTotalRepository {

    List<LectivoTotal> findAllByFacultadId(Integer facultadId);

    List<LectivoTotal> findAllByFacultadIdAndLectivoId(Integer facultadId, Integer lectivoId);

    List<LectivoTotal> findAllByFacultadIdAndLectivoIdAndTipoChequeraId(Integer facultadId, Integer lectivoId,
                                                                        Integer tipoChequeraId);

    Optional<LectivoTotal> findByFacultadIdAndLectivoIdAndTipoChequeraIdAndProductoId(Integer facultadId,
                                                                                        Integer lectivoId,
                                                                                        Integer tipoChequeraId,
                                                                                        Integer productoId);

}
