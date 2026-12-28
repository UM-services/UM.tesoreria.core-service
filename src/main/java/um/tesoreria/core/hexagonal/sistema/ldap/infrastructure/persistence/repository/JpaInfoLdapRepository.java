package um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.persistence.entity.InfoLdapEntity;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface JpaInfoLdapRepository extends JpaRepository<InfoLdapEntity, BigDecimal> {

    Optional<InfoLdapEntity> findByPersonaId(BigDecimal personaId);

}
