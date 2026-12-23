package um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.model.UsuarioLdap;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.ports.out.UsuarioLdapRepository;
import um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.persistence.mapper.LdapMapper;
import um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.persistence.repository.JpaUsuarioLdapRepository;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaUsuarioLdapRepositoryAdapter implements UsuarioLdapRepository {

    private final JpaUsuarioLdapRepository jpaRepository;
    private final LdapMapper mapper;

    @Override
    public Optional<UsuarioLdap> findFirstByDocumento(BigDecimal documento) {
        return jpaRepository.findFirstByDocumento(documento).map(mapper::toDomain);
    }

    @Override
    public UsuarioLdap save(UsuarioLdap usuarioLdap) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(usuarioLdap)));
    }

}
