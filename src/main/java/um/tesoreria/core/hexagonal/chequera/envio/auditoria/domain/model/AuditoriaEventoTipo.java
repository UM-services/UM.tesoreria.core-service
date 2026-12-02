package um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model;

/** Tipo de evento del historial de una chequera. */
public enum AuditoriaEventoTipo {
    /** Intento de envío (job masivo, shim o manual) y estado del ledger. */
    ENVIO,
    /** Impresión/emisión registrada en {@code chequera_c_impresion} / {@code chequera_d_impresion}. */
    IMPRESION,
    /** Marcas de confirmación del sender ({@code chequera_message_check}), agrupadas por día. */
    CONTROL
}
