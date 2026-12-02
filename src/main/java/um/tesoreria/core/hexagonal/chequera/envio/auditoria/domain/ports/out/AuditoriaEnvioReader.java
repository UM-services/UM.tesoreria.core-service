package um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEnvio;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEnvioFiltro;

import java.util.List;

/** Lectura del historial (ledger, jobs, control e impresiones) de las chequeras de un documento. */
public interface AuditoriaEnvioReader {

    List<AuditoriaEnvio> findAll(AuditoriaEnvioFiltro filtro);

}
