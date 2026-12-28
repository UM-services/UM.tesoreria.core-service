package um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.model.InfoLdap;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.ports.out.InfoLdapRepository;
import um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.persistence.mapper.LdapMapper;
import um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.persistence.repository.JpaInfoLdapRepository;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaInfoLdapRepositoryAdapter implements InfoLdapRepository {

    private final JpaInfoLdapRepository jpaRepository;
    private final LdapMapper mapper;

    @Override
    public Optional<InfoLdap> findByPersonaId(BigDecimal personaId) {
        return jpaRepository.findByPersonaId(personaId).map(mapper::toDomain);
    }

}
