package um.tesoreria.core.hexagonal.academico.plan.domain.ports.in;

import java.time.OffsetDateTime;

public interface SyncPlanUseCase {
    boolean exists(Integer facultadId, Integer planId);
    void create(Integer facultadId, Integer planId, String nombre, OffsetDateTime fecha, byte publicar);
}
