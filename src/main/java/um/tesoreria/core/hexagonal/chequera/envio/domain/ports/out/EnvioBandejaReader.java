package um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaFiltro;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaPagina;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaResumen;

import java.util.List;

/**
 * Lectura de la bandeja de control de envíos. Es de sólo lectura: combina el padrón
 * {@code vw_chequera_alta} con el ledger {@code chequera_envio_solicitud}.
 */
public interface EnvioBandejaReader {

    /** Contadores por facultad y sede del lectivo (con filtros opcionales). */
    List<EnvioBandejaResumen> resumen(Integer lectivoId, Integer facultadId, Integer geograficaId);

    /** Página de chequeras con su estado de envío. */
    EnvioBandejaPagina items(EnvioBandejaFiltro filtro);
}
