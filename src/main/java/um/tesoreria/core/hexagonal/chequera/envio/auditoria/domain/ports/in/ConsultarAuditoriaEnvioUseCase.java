package um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEnvio;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEnvioFiltro;

import java.util.List;

/** Consulta del historial de envíos/impresiones de las chequeras de un documento. */
public interface ConsultarAuditoriaEnvioUseCase {

    List<AuditoriaEnvio> consultar(AuditoriaEnvioFiltro filtro);

}
