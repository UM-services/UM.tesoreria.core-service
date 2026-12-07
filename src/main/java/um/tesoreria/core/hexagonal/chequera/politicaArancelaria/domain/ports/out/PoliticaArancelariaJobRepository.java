package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJob;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJobTarea;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaTareaEstado;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface PoliticaArancelariaJobRepository {

    PoliticaArancelariaJob create(PoliticaArancelariaJob job, List<PoliticaArancelariaJobTarea> tareas);

    Optional<PoliticaArancelariaJob> findById(Long jobId);

    Optional<PoliticaArancelariaJob> findWithLockById(Long jobId);

    Optional<PoliticaArancelariaJob> claimNextPending();

    List<PoliticaArancelariaJobTarea> findPendingTareas(Long jobId, Long afterTareaId, int size);

    List<PoliticaArancelariaJobTarea> findAllTareas(Long jobId);

    long countTareas(Long jobId, PoliticaArancelariaTareaEstado estado);

    long countTareasIn(Long jobId, List<PoliticaArancelariaTareaEstado> estados);

    PoliticaArancelariaJob update(PoliticaArancelariaJob job);

    PoliticaArancelariaJobTarea updateTarea(PoliticaArancelariaJobTarea tarea);

    boolean existsActive();

    boolean existsRealRunForLectivoSince(Integer lectivoId, LocalDateTime desde);

    List<PoliticaArancelariaJob> findPending();

    int requeueStale(OffsetDateTime heartbeatLimit);

    int deleteFinalizedBefore(OffsetDateTime finalizadoLimit);
}
