package um.tesoreria.core.hexagonal.chequera.emision.domain.ports.in;

import java.util.Collection;
import java.util.Set;

public interface FindSeriesConBorradorAbiertoUseCase {

    Set<Long> findSeriesConBorradorAbierto(Integer facultadId, Collection<Long> chequeraSerieIds);
}
