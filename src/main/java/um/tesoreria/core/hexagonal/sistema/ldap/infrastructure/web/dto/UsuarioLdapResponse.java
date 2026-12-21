package um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.web.dto;

import java.math.BigDecimal;

public record UsuarioLdapResponse(Long usuarioId, BigDecimal documento, String evento, String estado,
                                  String facultad) {
}
