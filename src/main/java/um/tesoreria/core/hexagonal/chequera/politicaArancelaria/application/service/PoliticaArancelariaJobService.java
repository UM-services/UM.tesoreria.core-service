package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJob;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJobEstado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJobTarea;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaPersonaResultado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaTareaEstado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaJobRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Operaciones de estado del job que usa el worker. Cada método es una transacción corta. */
@Service
@RequiredArgsConstructor
@Slf4j
public class PoliticaArancelariaJobService {

    private final PoliticaArancelariaJobRepository repository;
    private final TransactionOperations transaction;

    public Optional<PoliticaArancelariaJob> reclamarSiguiente() {
        return transaction.execute(status -> repository.claimNextPending().map(job -> {
            job.setEstado(PoliticaArancelariaJobEstado.EN_PROCESO);
            job.setHeartbeat(ahora());
            if (job.getIniciado() == null) {
                job.setIniciado(ahora());
            }
            return repository.update(job);
        }));
    }

    public List<PoliticaArancelariaJobTarea> tareasPendientes(Long jobId, Long afterTareaId, int size) {
        return repository.findPendingTareas(jobId, afterTareaId, size);
    }

    public Optional<PoliticaArancelariaJob> buscar(Long jobId) {
        return repository.findById(jobId);
    }

    public boolean estaCancelado(Long jobId) {
        return repository.findById(jobId)
                .map(job -> job.getEstado() == PoliticaArancelariaJobEstado.CANCELADO
                        || job.getEstado() == PoliticaArancelariaJobEstado.ERROR)
                .orElse(true);
    }

    public void registrarTarea(Long jobId, PoliticaArancelariaJobTarea tarea,
                               PoliticaArancelariaPersonaResultado resultado) {
        transaction.executeWithoutResult(status -> {
            PoliticaArancelariaTareaEstado estado = estado(resultado);
            tarea.setEstado(estado);
            tarea.setCuotasEvaluadas(resultado.getCuotasEvaluadas());
            tarea.setCuotasActualizadas(resultado.getCuotasActualizadas());
            tarea.setCuotasOmitidas(resultado.getCuotasOmitidas());
            tarea.setCuotasError(resultado.getCuotasError());
            tarea.setMensaje(recortar(mensaje(resultado), 500));
            tarea.setFinalizado(ahora());
            repository.updateTarea(tarea);

            repository.findWithLockById(jobId).ifPresent(job -> {
                job.setTareasOk(job.getTareasOk() + (estado == PoliticaArancelariaTareaEstado.OK ? 1 : 0));
                job.setTareasOmitidas(job.getTareasOmitidas()
                        + (estado == PoliticaArancelariaTareaEstado.OMITIDA ? 1 : 0));
                job.setTareasError(job.getTareasError()
                        + (estado == PoliticaArancelariaTareaEstado.ERROR ? 1 : 0));
                job.setTareasPendientes(Math.max(0, job.getTareasPendientes() - 1));
                job.setCuotasEvaluadas(job.getCuotasEvaluadas() + resultado.getCuotasEvaluadas());
                job.setCuotasActualizadas(job.getCuotasActualizadas() + resultado.getCuotasActualizadas());
                job.setCuotasOmitidas(job.getCuotasOmitidas() + resultado.getCuotasOmitidas());
                job.setCuotasError(job.getCuotasError() + resultado.getCuotasError());
                job.setImporte3Incremento(nz(job.getImporte3Incremento())
                        .add(nz(resultado.getImporte3Incremento())));
                job.setUltimaPersonaId(tarea.getPersonaId());
                job.setHeartbeat(ahora());
                repository.update(job);
            });
        });
    }

    public void completar(Long jobId) {
        transaction.executeWithoutResult(status -> repository.findWithLockById(jobId).ifPresent(job -> {
            job.setEstado(PoliticaArancelariaJobEstado.COMPLETADO);
            job.setFinalizado(ahora());
            job.setHeartbeat(ahora());
            job.setTareasPendientes((int) repository.countTareas(jobId, PoliticaArancelariaTareaEstado.PENDIENTE));
            repository.update(job);
        }));
    }

    public void marcarCancelado(Long jobId) {
        transaction.executeWithoutResult(status -> repository.findWithLockById(jobId).ifPresent(job -> {
            job.setEstado(PoliticaArancelariaJobEstado.CANCELADO);
            job.setFinalizado(ahora());
            job.setHeartbeat(ahora());
            repository.update(job);
        }));
    }

    public void marcarError(Long jobId, String mensaje) {
        transaction.executeWithoutResult(status -> repository.findWithLockById(jobId).ifPresent(job -> {
            job.setEstado(PoliticaArancelariaJobEstado.ERROR);
            job.setMensaje(recortar(mensaje, 500));
            job.setFinalizado(ahora());
            job.setHeartbeat(ahora());
            repository.update(job);
        }));
    }

    public int recuperarVencidos(long minutos) {
        Integer recuperados = transaction.execute(status ->
                repository.requeueStale(ahora().minusMinutes(minutos)));
        int total = Objects.requireNonNullElse(recuperados, 0);
        if (total > 0) {
            log.warn("P.A. masiva: {} job(s) reencolados por heartbeat vencido", total);
        }
        return total;
    }

    public int purgar(long dias) {
        Integer purgados = transaction.execute(status ->
                repository.deleteFinalizedBefore(ahora().minusDays(dias)));
        int total = Objects.requireNonNullElse(purgados, 0);
        if (total > 0) {
            log.info("P.A. masiva: {} job(s) finalizados eliminados", total);
        }
        return total;
    }

    private PoliticaArancelariaTareaEstado estado(PoliticaArancelariaPersonaResultado resultado) {
        if (resultado.getCuotasError() > 0) {
            return PoliticaArancelariaTareaEstado.ERROR;
        }
        return resultado.getCuotasActualizadas() > 0
                ? PoliticaArancelariaTareaEstado.OK : PoliticaArancelariaTareaEstado.OMITIDA;
    }

    private String mensaje(PoliticaArancelariaPersonaResultado resultado) {
        return "cuotas=" + resultado.getCuotasEvaluadas()
                + " actualizadas=" + resultado.getCuotasActualizadas()
                + " omitidas=" + resultado.getCuotasOmitidas()
                + " error=" + resultado.getCuotasError()
                + " seriesOmitidas=" + resultado.getSeriesOmitidas();
    }

    private static OffsetDateTime ahora() {
        return OffsetDateTime.now(ZoneOffset.UTC);
    }

    private static BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private static String recortar(String texto, int largo) {
        if (texto == null) {
            return null;
        }
        return texto.length() <= largo ? texto : texto.substring(0, largo);
    }
}
