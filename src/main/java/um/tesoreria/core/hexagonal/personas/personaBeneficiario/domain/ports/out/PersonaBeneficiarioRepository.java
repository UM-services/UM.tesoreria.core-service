package um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.ports.out;

import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.model.PersonaBeneficiario;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.model.PersonaBeneficiarioPersona;

import java.util.Optional;

public interface PersonaBeneficiarioRepository {

    Optional<PersonaBeneficiario> findByPersonaBeneficiarioId(Long personaBeneficiarioId);

    Optional<PersonaBeneficiario> findByPersonaUniqueId(Long personaUniqueId);

    PersonaBeneficiario save(PersonaBeneficiario personaBeneficiario);

    void deleteByPersonaUniqueId(Long personaUniqueId);

    Optional<PersonaBeneficiarioPersona> findPersonaByUniqueId(Long personaUniqueId);

}
