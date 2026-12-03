package um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioEvento;

/**
 * Bitácora append-only de los intentos de envío.
 *
 * <p>Sólo se agregan filas: nunca se actualiza ni se borra un evento. La auditoría la lee junto con
 * el ledger para reconstruir el historial por chequera.</p>
 */
public interface EnvioEventoRepository {

    EnvioEvento save(EnvioEvento evento);

}
