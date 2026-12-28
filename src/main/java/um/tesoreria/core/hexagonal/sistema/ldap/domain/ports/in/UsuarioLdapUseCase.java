package um.tesoreria.core.hexagonal.sistema.ldap.domain.ports.in;

import um.tesoreria.core.hexagonal.sistema.ldap.domain.model.UsuarioLdap;

import java.math.BigDecimal;

public interface UsuarioLdapUseCase {

    UsuarioLdap findByDocumento(BigDecimal documento);

    UsuarioLdap add(UsuarioLdap usuarioLdap);

}
