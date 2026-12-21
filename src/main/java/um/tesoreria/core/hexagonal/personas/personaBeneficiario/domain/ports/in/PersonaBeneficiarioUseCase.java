package um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.ports.in;

import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.model.PersonaBeneficiario;

public interface PersonaBeneficiarioUseCase {

    PersonaBeneficiario findByPersonaUniqueId(Long personaUniqueId);

    PersonaBeneficiario add(PersonaBeneficiario personaBeneficiario);

    PersonaBeneficiario update(PersonaBeneficiario personaBeneficiario, Long personaBeneficiarioId);

    void delete(Long personaUniqueId);

}
