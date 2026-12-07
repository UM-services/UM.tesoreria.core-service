package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJob;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJobEstado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJobTarea;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaTareaEstado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaJobRepository;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.entity.PoliticaArancelariaJobEntity;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.mapper.PoliticaArancelariaJobMapper;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.repository.JpaPoliticaArancelariaJobRepository;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.repository.JpaPoliticaArancelariaJobTareaRepository;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaPoliticaArancelariaJobRepositoryAdapter implements PoliticaArancelariaJobRepository {

    private static final List<PoliticaArancelariaJobEstado> ACTIVOS = List.of(
            PoliticaArancelariaJobEstado.PENDIENTE,
            PoliticaArancelariaJobEstado.EN_PROCESO);

    private static final List<PoliticaArancelariaJobEstado> FINALIZADOS = List.of(
            PoliticaArancelariaJobEstado.COMPLETADO,
            PoliticaArancelariaJobEstado.CANCELADO,
            PoliticaArancelariaJobEstado.ERROR);

    private final JpaPoliticaArancelariaJobRepository jobRepository;
    private final JpaPoliticaArancelariaJobTareaRepository tareaRepository;
    private final PoliticaArancelariaJobMapper mapper;

    @Override
    public PoliticaArancelariaJob create(PoliticaArancelariaJob job, List<PoliticaArancelariaJobTarea> tareas) {
        PoliticaArancelariaJobEntity entity = jobRepository.saveAndFlush(mapper.toEntity(job));
        tareas.forEach(tarea -> tarea.setJobId(entity.getJobId()));
        tareaRepository.saveAll(tareas.stream().map(mapper::toEntity).toList());
        return mapper.toDomain(entity);
    }

    @Override
    public Optional<PoliticaArancelariaJob> findById(Long jobId) {
        return jobRepository.findById(jobId).map(mapper::toDomain);
    }

    @Override
    public Optional<PoliticaArancelariaJob> findWithLockById(Long jobId) {
        return jobRepository.findWithLockByJobId(jobId).map(mapper::toDomain);
    }

    @Override
    public Optional<PoliticaArancelariaJob> claimNextPending() {
        return jobRepository.findFirstWithLockByEstadoOrderByJobIdAsc(PoliticaArancelariaJobEstado.PENDIENTE)
                .map(mapper::toDomain);
    }

    @Override
    public List<PoliticaArancelariaJobTarea> findPendingTareas(Long jobId, Long afterTareaId, int size) {
        long after = afterTareaId == null ? 0L : afterTareaId;
        return tareaRepository
                .findAllByJobIdAndEstadoAndTareaIdGreaterThanOrderByTareaIdAsc(
                        jobId, PoliticaArancelariaTareaEstado.PENDIENTE, after,
                        PageRequest.of(0, Math.max(1, size)))
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<PoliticaArancelariaJobTarea> findAllTareas(Long jobId) {
        return tareaRepository.findAllByJobIdOrderByTareaIdAsc(jobId).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public long countTareas(Long jobId, PoliticaArancelariaTareaEstado estado) {
        return tareaRepository.countByJobIdAndEstado(jobId, estado);
    }

    @Override
    public long countTareasIn(Long jobId, List<PoliticaArancelariaTareaEstado> estados) {
        return tareaRepository.countByJobIdAndEstadoIn(jobId, estados);
    }

    @Override
    public PoliticaArancelariaJob update(PoliticaArancelariaJob job) {
        return mapper.toDomain(jobRepository.save(mapper.toEntity(job)));
    }

    @Override
    public PoliticaArancelariaJobTarea updateTarea(PoliticaArancelariaJobTarea tarea) {
        return mapper.toDomain(tareaRepository.save(mapper.toEntity(tarea)));
    }

    @Override
    public boolean existsActive() {
        return jobRepository.existsByEstadoIn(ACTIVOS);
    }

    @Override
    public boolean existsRealRunForLectivoSince(Integer lectivoId, LocalDateTime desde) {
        return jobRepository.existsByLectivoIdAndDryRunFalseAndCreatedGreaterThanEqual(lectivoId, desde);
    }

    @Override
    public List<PoliticaArancelariaJob> findPending() {
        return jobRepository.findAllByEstadoInOrderByJobIdAsc(ACTIVOS).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public int requeueStale(OffsetDateTime heartbeatLimit) {
        List<PoliticaArancelariaJobEntity> vencidos = jobRepository.findAllByEstadoAndHeartbeatBefore(
                PoliticaArancelariaJobEstado.EN_PROCESO, heartbeatLimit);
        vencidos.forEach(job -> {
            job.setEstado(PoliticaArancelariaJobEstado.PENDIENTE);
            job.setHeartbeat(null);
        });
        jobRepository.saveAll(vencidos);
        return vencidos.size();
    }

    @Override
    public int deleteFinalizedBefore(OffsetDateTime finalizadoLimit) {
        List<PoliticaArancelariaJobEntity> viejos = jobRepository.findAllByEstadoInAndFinalizadoBefore(
                FINALIZADOS, finalizadoLimit);
        jobRepository.deleteAll(viejos);
        return viejos.size();
    }
}
