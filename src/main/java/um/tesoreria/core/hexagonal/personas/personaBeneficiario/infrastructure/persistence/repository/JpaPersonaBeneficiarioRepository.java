package um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.persistence.entity.PersonaBeneficiarioEntity;

import java.util.Optional;

@Repository
public interface JpaPersonaBeneficiarioRepository extends JpaRepository<PersonaBeneficiarioEntity, Long> {

    Optional<PersonaBeneficiarioEntity> findByPersonaBeneficiarioId(Long personaBeneficiarioId);

    Optional<PersonaBeneficiarioEntity> findByPersonaUniqueId(Long personaUniqueId);

    void deleteByPersonaUniqueId(Long personaUniqueId);

}
