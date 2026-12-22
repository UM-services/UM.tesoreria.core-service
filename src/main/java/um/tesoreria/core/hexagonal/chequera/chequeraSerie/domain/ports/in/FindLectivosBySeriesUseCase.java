package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in;

import java.util.Collection;
import java.util.Map;

public interface FindLectivosBySeriesUseCase {

    record Clave(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
    }

    Map<Clave, Integer> findLectivos(Collection<Clave> claves);
}
