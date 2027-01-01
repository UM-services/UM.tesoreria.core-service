package um.tesoreria.core.hexagonal.sistema.ldap.domain.ports.in;

import um.tesoreria.core.hexagonal.sistema.ldap.domain.model.InfoLdap;

import java.math.BigDecimal;

public interface InfoLdapUseCase {

    InfoLdap findByPersonaId(BigDecimal personaId);

}
