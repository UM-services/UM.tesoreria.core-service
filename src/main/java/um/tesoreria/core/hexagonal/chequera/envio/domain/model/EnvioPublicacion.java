package um.tesoreria.core.hexagonal.chequera.envio.domain.model;

/**
 * Resultado de publicar el envío de una chequera hacia el sender.
 *
 * <p>{@link Estado#YA_ENVIADA} y {@link Estado#EN_CURSO} no son envíos encolados: el ledger no
 * publicó nada. El masivo los registra como omisión en lugar de dejar la tarea {@code ENCOLADA}
 * esperando un acuse que nunca va a llegar.</p>
 */
public record EnvioPublicacion(Estado estado, String mensaje) {

    public enum Estado { ENCOLADA, YA_ENVIADA, EN_CURSO }

}
