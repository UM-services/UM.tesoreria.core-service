package um.tesoreria.core.hexagonal.chequera.proceso.application.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.BloqueoProceso;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.EstadoJobProceso;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.InicioJobProceso;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoChequera;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoEstado;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.ports.out.ProcesoChequeraGateway;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.ports.out.ProcesoChequeraRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Avanza el proceso encadenado: EMISIÓN de borradores → EXTENDER_DÉBITOS → MAILING.
 *
 * <p>No ejecuta el trabajo: crea los jobs hijos (que tienen su propio worker) y espera su estado.
 * El bloqueo del alcance lo conserva el proceso durante las tres fases; los jobs hijos no lo
 * liberan. Pares distintos avanzan en el mismo tick.</p>
 */
@Component
@Slf4j
public class ProcesoChequeraWorker {

    private static final String TIPO_PROCESO = "PROCESO";
    private static final String GENERACION_SIN_BORRADORES = "GENERACION_SIN_BORRADORES";
    private static final String ENVIO_SIN_TAREAS = "ENVIO_SIN_TAREAS";
    private static final String ENVIO_EXTENDER_DEBITOS = "EXTENDER_DEBITOS";
    private static final String ENVIO_MAILING = "MAILING";

    private final ProcesoChequeraRepository repository;
    private final ProcesoChequeraGateway gateway;
    private final AtomicBoolean procesando = new AtomicBoolean(false);
    private final int mailingMaxConcurrentes;
    private final long retentionDays;

    public ProcesoChequeraWorker(ProcesoChequeraRepository repository,
                                 ProcesoChequeraGateway gateway,
                                 @Value("${tesoreria.chequera-proceso.mailing-max-concurrentes:1}")
                                 int mailingMaxConcurrentes,
                                 @Value("${tesoreria.chequera-proceso.retention-days:30}")
                                 long retentionDays) {
        this.repository = repository;
        this.gateway = gateway;
        this.mailingMaxConcurrentes = Math.max(1, mailingMaxConcurrentes);
        this.retentionDays = retentionDays;
    }

    @Scheduled(fixedDelayString = "${tesoreria.chequera-proceso.delay-ms:3000}")
    public void despachar() {
        if (!procesando.compareAndSet(false, true)) {
            return;
        }
        try {
            for (ProcesoChequera proceso : repository.findAvanzables()) {
                try {
                    avanzar(proceso);
                } catch (RuntimeException e) {
                    log.error("Chequeras: el proceso {} falló al avanzar", proceso.getProcesoId(), e);
                    fallar(proceso, "Error de infraestructura: " + e.getMessage());
                }
            }
        } finally {
            procesando.set(false);
        }
    }

    @Scheduled(fixedDelayString = "${tesoreria.chequera-proceso.limpieza-ms:300000}")
    public void limpiarBloqueosHuerfanos() {
        try {
            for (BloqueoProceso lock : gateway.todos()) {
                if (!TIPO_PROCESO.equals(lock.getTipo())) {
                    continue;
                }
                if (repository.findActivoByAlcance(lock.getLectivoId(), lock.getFacultadId(),
                        lock.getGeograficaId()).isEmpty()) {
                    gateway.liberar(lock.getLectivoId(), lock.getFacultadId(), lock.getGeograficaId());
                    log.warn("Chequeras: se liberó el bloqueo huérfano de {}/{}/{}",
                            lock.getLectivoId(), lock.getFacultadId(), lock.getGeograficaId());
                }
            }
        } catch (RuntimeException e) {
            log.error("Chequeras: error al limpiar bloqueos huérfanos", e);
        }
    }

    @Scheduled(cron = "0 40 4 * * *")
    public void purgarFinalizados() {
        try {
            int purgados = repository.deleteFinalizedBefore(ahora().minusDays(retentionDays));
            if (purgados > 0) {
                log.info("Chequeras: {} proceso(s) finalizados eliminados", purgados);
            }
        } catch (RuntimeException e) {
            log.error("Chequeras: error al purgar procesos finalizados", e);
        }
    }

    private void avanzar(ProcesoChequera proceso) {
        ProcesoChequera actual = repository.findByProcesoId(proceso.getProcesoId()).orElse(null);
        if (actual == null || actual.getEstado().terminal()) {
            return;
        }
        switch (actual.getEstado()) {
            case PENDIENTE -> iniciarEmision(actual);
            case EMITIENDO -> evaluarEmision(actual);
            case EXTENDIENDO -> evaluarDebitos(actual);
            case ENVIANDO -> evaluarMailing(actual);
            default -> {
            }
        }
    }

    private void iniciarEmision(ProcesoChequera proceso) {
        InicioJobProceso resultado = gateway.iniciarEmision(proceso.getLectivoId(), proceso.getFacultadId(),
                proceso.getGeograficaId(), proceso.getClaseChequeraId(), proceso.isSoloNoEnviadas(),
                proceso.getClaseChequeraId() == null, false);
        if (resultado.errorCodigo() != null) {
            if (GENERACION_SIN_BORRADORES.equals(resultado.errorCodigo())) {
                if (proceso.getEmitidasOk() > 0) {
                    proceso.setEstado(ProcesoEstado.EXTENDIENDO);
                    guardar(proceso);
                } else {
                    completar(proceso, "Sin borradores abiertos para el alcance; no se envió nada");
                }
                return;
            }
            throw new IllegalStateException(resultado.errorMensaje());
        }
        proceso.setJobEmisionId(resultado.jobId());
        proceso.setTotalBorradores(resultado.totalTareas());
        proceso.setEstado(ProcesoEstado.EMITIENDO);
        if (proceso.getIniciado() == null) {
            proceso.setIniciado(ahora());
        }
        guardar(proceso);
        log.info("Chequeras: proceso {} inició la emisión (job {})", proceso.getProcesoId(), resultado.jobId());
    }

    private void evaluarEmision(ProcesoChequera proceso) {
        EstadoJobProceso job;
        try {
            job = gateway.resumenEmision(proceso.getJobEmisionId());
        } catch (RuntimeException e) {
            fallar(proceso, "El job de emisión ya no existe");
            return;
        }
        String estado = job.estado();
        if ("PENDIENTE".equals(estado) || "EN_PROCESO".equals(estado)) {
            guardar(proceso);
            return;
        }
        if ("CANCELADO".equals(estado)) {
            cancelar(proceso, "El job de emisión fue cancelado");
            return;
        }
        if ("ERROR".equals(estado)) {
            fallar(proceso, "El job de emisión terminó con error: " + job.mensaje());
            return;
        }
        proceso.setEmitidasOk(job.tareasOk());
        proceso.setEmitidasOmitidas(job.tareasOmitidas());
        proceso.setEmitidasError(job.tareasError());
        if (proceso.getEmitidasOk() == 0) {
            completar(proceso, "No se emitió ningún borrador; no se envió nada");
            return;
        }
        proceso.setEstado(ProcesoEstado.EXTENDIENDO);
        guardar(proceso);
    }

    private void evaluarDebitos(ProcesoChequera proceso) {
        if (proceso.getJobDebitosId() == null) {
            InicioJobProceso resultado = gateway.iniciarEnvio(ENVIO_EXTENDER_DEBITOS, proceso.getLectivoId(),
                    proceso.getFacultadId(), proceso.getGeograficaId(), proceso.isSoloNoEnviadas(),
                    proceso.isCodigoBarras());
            if (resultado.errorCodigo() != null) {
                if (ENVIO_SIN_TAREAS.equals(resultado.errorCodigo())) {
                    completar(proceso, "No hay chequeras para extender débitos");
                    return;
                }
                throw new IllegalStateException(resultado.errorMensaje());
            }
            proceso.setJobDebitosId(resultado.jobId());
            guardar(proceso);
            return;
        }
        EstadoJobProceso job;
        try {
            job = gateway.resumenEnvio(proceso.getJobDebitosId());
        } catch (RuntimeException e) {
            fallar(proceso, "El job de débitos ya no existe");
            return;
        }
        String estado = job.estado();
        if ("PENDIENTE".equals(estado) || "EN_PROCESO".equals(estado)) {
            guardar(proceso);
            return;
        }
        if ("CANCELADO".equals(estado)) {
            cancelar(proceso, "El job de débitos fue cancelado");
            return;
        }
        if ("ERROR".equals(estado)) {
            fallar(proceso, "El job de débitos terminó con error: " + job.mensaje());
            return;
        }
        proceso.setDebitosOk(job.tareasOk());
        proceso.setDebitosError(job.tareasError());
        proceso.setEstado(ProcesoEstado.ENVIANDO);
        guardar(proceso);
    }

    private void evaluarMailing(ProcesoChequera proceso) {
        if (proceso.getJobMailingId() == null) {
            if (gateway.contarMailingsActivos() >= mailingMaxConcurrentes) {
                guardar(proceso);
                return;
            }
            InicioJobProceso resultado = gateway.iniciarEnvio(ENVIO_MAILING, proceso.getLectivoId(),
                    proceso.getFacultadId(), proceso.getGeograficaId(), proceso.isSoloNoEnviadas(),
                    proceso.isCodigoBarras());
            if (resultado.errorCodigo() != null) {
                if (ENVIO_SIN_TAREAS.equals(resultado.errorCodigo())) {
                    completar(proceso, "No hay chequeras no enviadas para el alcance");
                    return;
                }
                throw new IllegalStateException(resultado.errorMensaje());
            }
            proceso.setJobMailingId(resultado.jobId());
            guardar(proceso);
            log.info("Chequeras: proceso {} inició el mailing (job {})",
                    proceso.getProcesoId(), resultado.jobId());
            return;
        }
        EstadoJobProceso job;
        try {
            job = gateway.resumenEnvio(proceso.getJobMailingId());
        } catch (RuntimeException e) {
            fallar(proceso, "El job de mailing ya no existe");
            return;
        }
        String estado = job.estado();
        if ("PENDIENTE".equals(estado) || "EN_PROCESO".equals(estado)) {
            guardar(proceso);
            return;
        }
        if ("CANCELADO".equals(estado)) {
            cancelar(proceso, "El job de mailing fue cancelado");
            return;
        }
        if ("ERROR".equals(estado)) {
            fallar(proceso, "El job de mailing terminó con error: " + job.mensaje());
            return;
        }
        proceso.setEnviadasOk(job.tareasOk());
        proceso.setEnviadasOmitidas(job.tareasOmitidas());
        proceso.setEnviadasError(job.tareasError());
        completar(proceso, "Proceso completado");
    }

    private void completar(ProcesoChequera proceso, String mensaje) {
        proceso.setEstado(ProcesoEstado.COMPLETADO);
        proceso.setMensaje(recortar(mensaje));
        cerrar(proceso);
    }

    private void fallar(ProcesoChequera proceso, String mensaje) {
        proceso.setEstado(ProcesoEstado.ERROR);
        proceso.setMensaje(recortar(mensaje));
        cerrar(proceso);
    }

    private void cancelar(ProcesoChequera proceso, String mensaje) {
        proceso.setEstado(ProcesoEstado.CANCELADO);
        proceso.setMensaje(recortar(mensaje));
        cerrar(proceso);
    }

    private void cerrar(ProcesoChequera proceso) {
        proceso.setFinalizado(ahora());
        proceso.setHeartbeat(ahora());
        guardar(proceso);
        gateway.liberar(proceso.getLectivoId(), proceso.getFacultadId(), proceso.getGeograficaId());
        log.info("Chequeras: proceso {} terminó como {} ({})", proceso.getProcesoId(),
                proceso.getEstado(), proceso.getMensaje());
    }

    private void guardar(ProcesoChequera proceso) {
        proceso.setHeartbeat(ahora());
        repository.update(proceso);
    }

    private static String recortar(String texto) {
        if (texto == null) {
            return null;
        }
        return texto.length() <= 500 ? texto : texto.substring(0, 500);
    }

    private static OffsetDateTime ahora() {
        return OffsetDateTime.now(ZoneOffset.UTC);
    }
}
