package um.tesoreria.core.hexagonal.chequera.proceso.application.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.alcance.application.AlcanceLockService;
import um.tesoreria.core.hexagonal.chequera.alcance.domain.model.AlcanceChequera;
import um.tesoreria.core.hexagonal.chequera.alcance.domain.model.AlcanceLock;
import um.tesoreria.core.hexagonal.chequera.emision.application.exception.EmisionException;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.FiltroGeneracion;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.GeneracionJob;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.GeneracionJobEstado;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.in.GeneracionBorradoresUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.domain.service.ReglasEmision;
import um.tesoreria.core.hexagonal.chequera.envio.application.exception.EnvioException;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioJob;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioJobEstado;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioOperacion;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.FiltroEnvio;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in.EnvioMasivoUseCase;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoChequera;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoEstado;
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

    private final ProcesoChequeraRepository repository;
    private final AlcanceLockService lockService;
    private final GeneracionBorradoresUseCase generacion;
    private final EnvioMasivoUseCase envio;
    private final AtomicBoolean procesando = new AtomicBoolean(false);
    private final int mailingMaxConcurrentes;
    private final long retentionDays;

    public ProcesoChequeraWorker(ProcesoChequeraRepository repository,
                                 AlcanceLockService lockService,
                                 GeneracionBorradoresUseCase generacion,
                                 EnvioMasivoUseCase envio,
                                 @Value("${tesoreria.chequera-proceso.mailing-max-concurrentes:1}")
                                 int mailingMaxConcurrentes,
                                 @Value("${tesoreria.chequera-proceso.retention-days:30}")
                                 long retentionDays) {
        this.repository = repository;
        this.lockService = lockService;
        this.generacion = generacion;
        this.envio = envio;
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
            for (AlcanceLock lock : lockService.todos()) {
                if (!AlcanceLock.TIPO_PROCESO.equals(lock.getTipo())) {
                    continue;
                }
                AlcanceChequera alcance = lock.alcance();
                if (repository.findActivoByAlcance(alcance.lectivoId(), alcance.facultadId(),
                        alcance.geograficaId()).isEmpty()) {
                    lockService.liberar(alcance);
                    log.warn("Chequeras: se liberó el bloqueo huérfano de {}/{}/{}",
                            alcance.lectivoId(), alcance.facultadId(), alcance.geograficaId());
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
        GeneracionJob job;
        try {
            job = generacion.iniciarEmisionDirectaInterna(filtroEmision(proceso), null);
        } catch (EmisionException e) {
            if (ReglasEmision.GENERACION_SIN_BORRADORES.equals(e.getCodigo())) {
                if (proceso.getEmitidasOk() > 0) {
                    proceso.setEstado(ProcesoEstado.EXTENDIENDO);
                    guardar(proceso);
                } else {
                    completar(proceso, "Sin borradores abiertos para el alcance; no se envió nada");
                }
                return;
            }
            throw e;
        }
        proceso.setJobEmisionId(job.getJobId());
        proceso.setTotalBorradores(job.getTotalTareas());
        proceso.setEstado(ProcesoEstado.EMITIENDO);
        if (proceso.getIniciado() == null) {
            proceso.setIniciado(ahora());
        }
        guardar(proceso);
        log.info("Chequeras: proceso {} inició la emisión (job {})", proceso.getProcesoId(), job.getJobId());
    }

    private void evaluarEmision(ProcesoChequera proceso) {
        GeneracionJob job;
        try {
            job = generacion.resumen(proceso.getJobEmisionId());
        } catch (RuntimeException e) {
            fallar(proceso, "El job de emisión ya no existe");
            return;
        }
        GeneracionJobEstado estado = job.getEstado();
        if (estado == GeneracionJobEstado.PENDIENTE || estado == GeneracionJobEstado.EN_PROCESO) {
            guardar(proceso);
            return;
        }
        if (estado == GeneracionJobEstado.CANCELADO) {
            cancelar(proceso, "El job de emisión fue cancelado");
            return;
        }
        if (estado == GeneracionJobEstado.ERROR) {
            fallar(proceso, "El job de emisión terminó con error: " + job.getMensaje());
            return;
        }
        proceso.setEmitidasOk(job.getTareasOk());
        proceso.setEmitidasOmitidas(job.getTareasOmitidas());
        proceso.setEmitidasError(job.getTareasError());
        if (proceso.getEmitidasOk() == 0) {
            completar(proceso, "No se emitió ningún borrador; no se envió nada");
            return;
        }
        proceso.setEstado(ProcesoEstado.EXTENDIENDO);
        guardar(proceso);
    }

    private void evaluarDebitos(ProcesoChequera proceso) {
        if (proceso.getJobDebitosId() == null) {
            EnvioJob job;
            try {
                job = envio.iniciarInterno(filtroEnvio(proceso, EnvioOperacion.EXTENDER_DEBITOS), null);
            } catch (EnvioException e) {
                if ("ENVIO_SIN_TAREAS".equals(e.getCodigo())) {
                    completar(proceso, "No hay chequeras para extender débitos");
                    return;
                }
                throw e;
            }
            proceso.setJobDebitosId(job.getJobId());
            guardar(proceso);
            return;
        }
        EnvioJob job;
        try {
            job = envio.resumen(proceso.getJobDebitosId());
        } catch (RuntimeException e) {
            fallar(proceso, "El job de débitos ya no existe");
            return;
        }
        EnvioJobEstado estado = job.getEstado();
        if (estado == EnvioJobEstado.PENDIENTE || estado == EnvioJobEstado.EN_PROCESO) {
            guardar(proceso);
            return;
        }
        if (estado == EnvioJobEstado.CANCELADO) {
            cancelar(proceso, "El job de débitos fue cancelado");
            return;
        }
        if (estado == EnvioJobEstado.ERROR) {
            fallar(proceso, "El job de débitos terminó con error: " + job.getMensaje());
            return;
        }
        proceso.setDebitosOk(job.getTareasOk());
        proceso.setDebitosError(job.getTareasError());
        proceso.setEstado(ProcesoEstado.ENVIANDO);
        guardar(proceso);
    }

    private void evaluarMailing(ProcesoChequera proceso) {
        if (proceso.getJobMailingId() == null) {
            if (envio.contarMailingsActivos() >= mailingMaxConcurrentes) {
                guardar(proceso);
                return;
            }
            EnvioJob job;
            try {
                job = envio.iniciarInterno(filtroEnvio(proceso, EnvioOperacion.MAILING), null);
            } catch (EnvioException e) {
                if ("ENVIO_SIN_TAREAS".equals(e.getCodigo())) {
                    completar(proceso, "No hay chequeras no enviadas para el alcance");
                    return;
                }
                throw e;
            }
            proceso.setJobMailingId(job.getJobId());
            guardar(proceso);
            log.info("Chequeras: proceso {} inició el mailing (job {})",
                    proceso.getProcesoId(), job.getJobId());
            return;
        }
        EnvioJob job;
        try {
            job = envio.resumen(proceso.getJobMailingId());
        } catch (RuntimeException e) {
            fallar(proceso, "El job de mailing ya no existe");
            return;
        }
        EnvioJobEstado estado = job.getEstado();
        if (estado == EnvioJobEstado.PENDIENTE || estado == EnvioJobEstado.EN_PROCESO) {
            guardar(proceso);
            return;
        }
        if (estado == EnvioJobEstado.CANCELADO) {
            cancelar(proceso, "El job de mailing fue cancelado");
            return;
        }
        if (estado == EnvioJobEstado.ERROR) {
            fallar(proceso, "El job de mailing terminó con error: " + job.getMensaje());
            return;
        }
        proceso.setEnviadasOk(job.getTareasOk());
        proceso.setEnviadasOmitidas(job.getTareasOmitidas());
        proceso.setEnviadasError(job.getTareasError());
        completar(proceso, "Proceso completado");
    }

    private FiltroGeneracion filtroEmision(ProcesoChequera proceso) {
        return FiltroGeneracion.builder()
                .lectivoId(proceso.getLectivoId())
                .facultadId(proceso.getFacultadId())
                .geograficaId(proceso.getGeograficaId())
                .claseChequeraId(proceso.getClaseChequeraId())
                .soloNoEnviadas(proceso.isSoloNoEnviadas())
                .soloClasesEnviables(proceso.getClaseChequeraId() == null)
                .forzarDeuda(false)
                .build();
    }

    private FiltroEnvio filtroEnvio(ProcesoChequera proceso, EnvioOperacion operacion) {
        return FiltroEnvio.builder()
                .operacion(operacion)
                .lectivoId(proceso.getLectivoId())
                .facultadId(proceso.getFacultadId())
                .geograficaId(proceso.getGeograficaId())
                .soloNoEnviadas(proceso.isSoloNoEnviadas())
                .codigoBarras(proceso.isCodigoBarras())
                .build();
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
        lockService.liberar(new AlcanceChequera(proceso.getLectivoId(), proceso.getFacultadId(),
                proceso.getGeograficaId()));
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
