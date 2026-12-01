package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.dto;

/**
 * Filtro de la bandeja de control de envíos.
 *
 * <p>{@code lectivoId} es obligatorio. {@code estado} admite {@code ENVIADA}, {@code PENDIENTE},
 * {@code FALLIDA} u {@code OMITIDA}; {@code page} es base 0.</p>
 */
public record BandejaEnvioRequest(
        Integer lectivoId,
        Integer facultadId,
        Integer geograficaId,
        String estado,
        String texto,
        Integer page,
        Integer size) {
}
