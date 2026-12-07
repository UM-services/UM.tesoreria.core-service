package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service.PoliticaArancelariaJobService;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service.PoliticaArancelariaMasivaProperties;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContexto;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJob;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJobTarea;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaPersonaResultado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in.AplicarPoliticaPersonaUseCase;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Semaphore;

/** Procesa una corrida de P.A. tarea por tarea, en un hilo propio. */
@Component
@Slf4j
public class PoliticaArancelariaJobWorker {

    private final PoliticaArancelariaJobService jobService;
    private final AplicarPoliticaPersonaUseCase personaUseCase;
    private final PoliticaArancelariaMasivaProperties properties;
    private final TaskExecutor executor;
    private final Clock clock;
    private final Semaphore slots = new Semaphore(1);

    public PoliticaArancelariaJobWorker(PoliticaArancelariaJobService jobService,
                                        AplicarPoliticaPersonaUseCase personaUseCase,
                                        PoliticaArancelariaMasivaProperties properties,
                                        @Qualifier("politicaArancelariaJobExecutor") TaskExecutor executor,
                                        Clock clock) {
        this.jobService = jobService;
        this.personaUseCase = personaUseCase;
        this.properties = properties;
        this.executor = executor;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "${tesoreria.politica-arancelaria.masiva.delay-ms:5000}")
    public void despachar() {
        if (!slots.tryAcquire()) {
            return;
        }
        try {
            Optional<PoliticaArancelariaJob> reclamado = jobService.reclamarSiguiente();
            if (reclamado.isEmpty()) {
                slots.release();
                return;
            }
            Long jobId = reclamado.get().getJobId();
            executor.execute(() -> {
                try {
                    procesar(jobId);
                } catch (RuntimeException e) {
                    log.error("P.A. masiva: job {} terminó con error de infraestructura", jobId, e);
                    jobService.marcarError(jobId, "Error de infraestructura: " + e.getMessage());
                } finally {
                    slots.release();
                }
            });
        } catch (RuntimeException e) {
            slots.release();
            log.error("P.A. masiva: no se pudo reclamar el próximo job", e);
        }
    }

    @Scheduled(fixedDelayString = "${tesoreria.politica-arancelaria.masiva.recovery-delay-ms:300000}")
    public void recuperarVencidos() {
        try {
            jobService.recuperarVencidos(properties.getStaleMinutes());
        } catch (RuntimeException e) {
            log.error("P.A. masiva: error al recuperar jobs vencidos", e);
        }
    }

    @Scheduled(cron = "0 40 4 * * *")
    public void purgarFinalizados() {
        try {
            jobService.purgar(properties.getRetentionDays());
        } catch (RuntimeException e) {
            log.error("P.A. masiva: error al purgar jobs finalizados", e);
        }
    }

    private void procesar(Long jobId) {
        PoliticaArancelariaJob job = jobService.buscar(jobId).orElse(null);
        if (job == null) {
            return;
        }
        long afterTareaId = 0L;
        while (true) {
            List<PoliticaArancelariaJobTarea> tareas = jobService.tareasPendientes(
                    jobId, afterTareaId, properties.getPageSize());
            if (tareas.isEmpty()) {
                break;
            }
            for (PoliticaArancelariaJobTarea tarea : tareas) {
                if (jobService.estaCancelado(jobId)) {
                    jobService.marcarCancelado(jobId);
                    return;
                }
                PoliticaArancelariaPersonaResultado resultado;
                try {
                    resultado = personaUseCase.procesar(tarea.getPersonaId(), tarea.getDocumentoId(),
                            contexto(job, tarea));
                } catch (RuntimeException e) {
                    log.error("P.A. masiva: la persona {} falló en el job {}",
                            tarea.getPersonaId(), jobId, e);
                    resultado = PoliticaArancelariaPersonaResultado.builder()
                            .personaId(tarea.getPersonaId())
                            .documentoId(tarea.getDocumentoId())
                            .dryRun(job.isDryRun())
                            .cuotasError(1)
                            .build();
                }
                jobService.registrarTarea(jobId, tarea, resultado);
                afterTareaId = tarea.getTareaId();
                esperarTurno();
            }
        }
        if (jobService.estaCancelado(jobId)) {
            jobService.marcarCancelado(jobId);
            return;
        }
        jobService.completar(jobId);
    }

    private PoliticaArancelariaContexto contexto(PoliticaArancelariaJob job, PoliticaArancelariaJobTarea tarea) {
        return new PoliticaArancelariaContexto(LocalDate.now(clock), job.getLectivoId(), job.isDryRun(),
                job.getPlazoDias(), job.isUsarReferencia(), job.isMarcarManual(),
                job.getJobId(), tarea.getTareaId());
    }

    private void esperarTurno() {
        if (properties.getThrottleMs() <= 0) {
            return;
        }
        try {
            Thread.sleep(properties.getThrottleMs());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
