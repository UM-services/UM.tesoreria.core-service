package um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.web.dto;

import java.math.BigDecimal;

public record UsuarioLdapRequest(Long usuarioId, BigDecimal documento, String evento, String estado,
                                 String facultad) {

    public UsuarioLdapRequest {
        if (documento == null) {
            documento = BigDecimal.ZERO;
        }
        if (evento == null) {
            evento = "";
        }
        if (estado == null) {
            estado = "";
        }
        if (facultad == null) {
            facultad = "";
        }
    }

}
