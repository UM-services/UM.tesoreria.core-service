package um.tesoreria.core.hexagonal.personas.personaBeneficiario.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.application.exception.PersonaBeneficiarioException;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.model.PersonaBeneficiario;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.ports.in.PersonaBeneficiarioUseCase;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.ports.out.PersonaBeneficiarioRepository;

@Service
@RequiredArgsConstructor
public class PersonaBeneficiarioService implements PersonaBeneficiarioUseCase {

    private final PersonaBeneficiarioRepository repository;

    @Override
    public PersonaBeneficiario findByPersonaUniqueId(Long personaUniqueId) {
        PersonaBeneficiario personaBeneficiario = repository.findByPersonaUniqueId(personaUniqueId)
                .orElseThrow(() -> new PersonaBeneficiarioException(personaUniqueId, true));
        repository.findPersonaByUniqueId(personaUniqueId)
                .ifPresent(personaBeneficiario::setPersona);
        return personaBeneficiario;
    }

    @Override
    public PersonaBeneficiario add(PersonaBeneficiario personaBeneficiario) {
        return repository.save(personaBeneficiario);
    }

    @Override
    public PersonaBeneficiario update(PersonaBeneficiario newPersonaBeneficiario, Long personaBeneficiarioId) {
        return repository.findByPersonaBeneficiarioId(personaBeneficiarioId).map(personaBeneficiario -> {
            PersonaBeneficiario updated = PersonaBeneficiario.builder()
                    .personaBeneficiarioId(personaBeneficiarioId)
                    .personaUniqueId(newPersonaBeneficiario.getPersonaUniqueId())
                    .documento(newPersonaBeneficiario.getDocumento())
                    .apellidoNombre(newPersonaBeneficiario.getApellidoNombre())
                    .cuit(newPersonaBeneficiario.getCuit())
                    .cbu(newPersonaBeneficiario.getCbu())
                    .build();
            return repository.save(updated);
        }).orElseThrow(() -> new PersonaBeneficiarioException(personaBeneficiarioId));
    }

    @Override
    @Transactional
    public void delete(Long personaUniqueId) {
        repository.deleteByPersonaUniqueId(personaUniqueId);
    }

}
