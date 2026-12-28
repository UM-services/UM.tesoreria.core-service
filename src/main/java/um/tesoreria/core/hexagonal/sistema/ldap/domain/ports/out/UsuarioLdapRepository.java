package um.tesoreria.core.hexagonal.sistema.ldap.domain.ports.out;

import um.tesoreria.core.hexagonal.sistema.ldap.domain.model.UsuarioLdap;

import java.math.BigDecimal;
import java.util.Optional;

public interface UsuarioLdapRepository {

    Optional<UsuarioLdap> findFirstByDocumento(BigDecimal documento);

    UsuarioLdap save(UsuarioLdap usuarioLdap);

}
