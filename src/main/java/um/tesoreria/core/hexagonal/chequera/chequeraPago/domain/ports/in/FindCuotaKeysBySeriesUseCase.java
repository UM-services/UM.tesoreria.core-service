package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in;

import java.util.List;
import java.util.Set;

public interface FindCuotaKeysBySeriesUseCase {

    Set<String> findCuotaKeysBySeries(Integer facultadId, Integer tipoChequeraId, List<Long> chequeraSerieIds);
}
