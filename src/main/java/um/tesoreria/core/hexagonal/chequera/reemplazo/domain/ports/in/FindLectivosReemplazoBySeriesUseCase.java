package um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.in;

import java.util.Collection;
import java.util.Map;

public interface FindLectivosReemplazoBySeriesUseCase {

    record Clave(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
    }

    Map<Clave, Integer> findLectivos(Collection<Clave> claves);
}
