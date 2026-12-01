package um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaFiltro;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaPagina;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaResumen;

import java.util.List;

/** Consulta de la bandeja de control de envíos de chequeras. */
public interface ConsultarBandejaEnvioUseCase {

    List<EnvioBandejaResumen> resumen(Integer lectivoId, Integer facultadId, Integer geograficaId);

    EnvioBandejaPagina items(EnvioBandejaFiltro filtro);
}
