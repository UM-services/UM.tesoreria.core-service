package um.tesoreria.core.hexagonal.personas.legajo.domain.ports.in;

import um.tesoreria.core.hexagonal.personas.legajo.domain.model.LegajoKey;

import java.util.List;

public interface LegajoKeyUseCase {
    List<LegajoKey> findAllByUnifiedIn(List<String> keys);
    List<LegajoKey> findAllByFacultadIdAndUnifiedIn(Integer facultadId, List<String> keys);
}
