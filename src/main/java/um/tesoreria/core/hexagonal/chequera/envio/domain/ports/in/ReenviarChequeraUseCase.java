package um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioSolicitud;

/**
 * Reenvío deliberado de una chequera, aunque figure como enviada.
 *
 * <p>El ledger guarda una sola solicitud por chequera: si ya está {@code ENVIADO}, publicar de
 * nuevo es un no-op. Este caso de uso la reactiva explícitamente antes de volver a publicar, para
 * que el operador pueda mandar la chequera todas las veces que necesite. La sede se valida contra
 * el usuario que dispara la acción.</p>
 */
public interface ReenviarChequeraUseCase {

    EnvioSolicitud reenviar(Long chequeraId, Boolean copiaInformes, Boolean codigoBarras, Long userId);

}
