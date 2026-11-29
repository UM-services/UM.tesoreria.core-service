package um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioJob;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioJobDetalle;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.FiltroEnvio;

import java.util.List;

/** Operaciones masivas del envío de chequeras por facultad y sede. */
public interface EnvioMasivoUseCase {

    EnvioJob iniciar(FiltroEnvio filtro, Long usuarioId);

    /**
     * Igual que {@link #iniciar} pero sin tomar el bloqueo del alcance: lo usa el proceso
     * encadenado, que ya lo posee durante sus tres fases.
     */
    EnvioJob iniciarInterno(FiltroEnvio filtro, Long usuarioId);

    EnvioJobDetalle consultar(Long jobId);

    /** Cabecera del job sin sus tareas: la usa el proceso encadenado para hacer polling liviano. */
    EnvioJob resumen(Long jobId);

    EnvioJob cancelar(Long jobId);

    EnvioJob reintentar(Long jobId, boolean soloFallidas);

    List<EnvioJob> pendientes();

    /** Jobs de mailing activos (PENDIENTE o EN_PROCESO): el proceso limita su concurrencia. */
    long contarMailingsActivos();
}
