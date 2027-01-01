package um.tesoreria.core.hexagonal.personas.legajo.domain.ports.out;

import um.tesoreria.core.hexagonal.personas.legajo.domain.model.LegajoKey;

import java.util.List;

public interface LegajoKeyRepository {
    List<LegajoKey> findAllByUnifiedIn(List<String> keys);
    List<LegajoKey> findAllByFacultadIdAndUnifiedIn(Integer facultadId, List<String> keys);
}
