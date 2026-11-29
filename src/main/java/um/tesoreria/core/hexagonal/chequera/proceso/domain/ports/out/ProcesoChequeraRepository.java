package um.tesoreria.core.hexagonal.chequera.proceso.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoChequera;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoEstado;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface ProcesoChequeraRepository {

    ProcesoChequera create(ProcesoChequera proceso);

    Optional<ProcesoChequera> findByProcesoId(Long procesoId);

    Optional<ProcesoChequera> findWithLockByProcesoId(Long procesoId);

    List<ProcesoChequera> findAvanzables();

    List<ProcesoChequera> findPendientes();

    Optional<ProcesoChequera> findActivoByAlcance(Integer lectivoId, Integer facultadId, Integer geograficaId);

    ProcesoChequera update(ProcesoChequera proceso);

    int deleteFinalizedBefore(OffsetDateTime finalizadoLimite);

    List<ProcesoChequera> findAll();

    List<ProcesoChequera> findRecentByLectivo(Integer lectivoId);
}
