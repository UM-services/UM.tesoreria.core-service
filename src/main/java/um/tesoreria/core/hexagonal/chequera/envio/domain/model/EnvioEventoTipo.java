package um.tesoreria.core.hexagonal.chequera.envio.domain.model;

/** Transición registrada en la bitácora append-only del envío de una chequera. */
public enum EnvioEventoTipo {

    /** Alta de la solicitud en el ledger. */
    SOLICITUD,

    /** Reactivación deliberada para volver a enviar una chequera ya enviada. */
    REENVIO,

    /** El sender confirmó que el correo salió. */
    ENVIADO,

    /** El envío falló y queda disponible para el reintento. */
    FALLIDO,

    /** El envío no se hizo (sin cuotas, sin correos, documento vacío, retenida). */
    OMITIDO

}
