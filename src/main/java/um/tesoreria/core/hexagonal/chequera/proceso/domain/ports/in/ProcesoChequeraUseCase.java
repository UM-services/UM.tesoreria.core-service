package um.tesoreria.core.hexagonal.chequera.proceso.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.FiltroProceso;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoChequera;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoChequeraDetalle;

import java.util.List;

/**
 * Proceso encadenado por facultad y sede: emite los borradores abiertos, extiende débitos y envía
 * las chequeras no enviadas del alcance. Un proceso por par; pares distintos corren en paralelo.
 */
public interface ProcesoChequeraUseCase {

    List<ProcesoChequera> iniciar(FiltroProceso filtro, Long usuarioId);

    ProcesoChequeraDetalle consultar(Long procesoId);

    ProcesoChequera cancelar(Long procesoId);

    ProcesoChequera reanudar(Long procesoId, Long usuarioId);

    List<ProcesoChequera> pendientes();

    /** Últimos procesos del lectivo (incluye finalizados), para la pantalla de lote. */
    List<ProcesoChequera> historial(Integer lectivoId);
}
