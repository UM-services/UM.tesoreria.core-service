package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.dto;

/**
 * Reenvío manual de una chequera desde la auditoría o la emisión individual.
 *
 * <p>{@code copiaInformes} y {@code codigoBarras} son opcionales: nulos equivalen a {@code false}.</p>
 */
public record EnvioReenvioRequest(
        Long chequeraId,
        Boolean copiaInformes,
        Boolean codigoBarras) {
}
