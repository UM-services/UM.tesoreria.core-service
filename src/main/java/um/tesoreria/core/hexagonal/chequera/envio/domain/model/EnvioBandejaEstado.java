package um.tesoreria.core.hexagonal.chequera.envio.domain.model;

/**
 * Estado de una chequera en la bandeja de control de envíos.
 *
 * <p>La fuente de verdad del binario es {@code chequera_serie.enviado}; el ledger
 * {@code chequera_envio_solicitud} aporta el motivo cuando una chequera no se envió. Los estados
 * {@link #FALLIDA} y {@link #OMITIDA} siempre llevan un {@code motivo} con el estado del ledger
 * (por ejemplo {@code SIN_CORREOS} o {@code SIN_CUOTAS}).</p>
 */
public enum EnvioBandejaEstado {
    ENVIADA,
    PENDIENTE,
    FALLIDA,
    OMITIDA
}
