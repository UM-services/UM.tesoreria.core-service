package um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.model.LectivoTotal;

import java.util.List;

public interface LectivoTotalUseCase {

    List<LectivoTotal> findAllByFacultadId(Integer facultadId);

    List<LectivoTotal> findAllByLectivo(Integer facultadId, Integer lectivoId);

    List<LectivoTotal> findAllByTipo(Integer facultadId, Integer lectivoId, Integer tipoChequeraId);

    LectivoTotal findByProducto(Integer facultadId, Integer lectivoId, Integer tipoChequeraId, Integer productoId);

}
