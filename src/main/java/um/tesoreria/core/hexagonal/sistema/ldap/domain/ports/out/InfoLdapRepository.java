package um.tesoreria.core.hexagonal.sistema.ldap.domain.ports.out;

import um.tesoreria.core.hexagonal.sistema.ldap.domain.model.InfoLdap;

import java.math.BigDecimal;
import java.util.Optional;

public interface InfoLdapRepository {

    Optional<InfoLdap> findByPersonaId(BigDecimal personaId);

}
