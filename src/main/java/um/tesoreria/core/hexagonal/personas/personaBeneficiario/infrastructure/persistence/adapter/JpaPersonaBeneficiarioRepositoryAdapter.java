package um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueIdUseCase;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.model.PersonaBeneficiario;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.model.PersonaBeneficiarioPersona;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.ports.out.PersonaBeneficiarioRepository;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.persistence.entity.PersonaBeneficiarioEntity;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.persistence.mapper.PersonaBeneficiarioMapper;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.persistence.repository.JpaPersonaBeneficiarioRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaPersonaBeneficiarioRepositoryAdapter implements PersonaBeneficiarioRepository {

    private final JpaPersonaBeneficiarioRepository jpaRepository;
    private final PersonaBeneficiarioMapper mapper;
    private final GetPersonaByUniqueIdUseCase getPersonaByUniqueIdUseCase;

    @Override
    public Optional<PersonaBeneficiario> findByPersonaBeneficiarioId(Long personaBeneficiarioId) {
        return jpaRepository.findByPersonaBeneficiarioId(personaBeneficiarioId).map(mapper::toDomain);
    }

    @Override
    public Optional<PersonaBeneficiario> findByPersonaUniqueId(Long personaUniqueId) {
        return jpaRepository.findByPersonaUniqueId(personaUniqueId).map(mapper::toDomain);
    }

    @Override
    public PersonaBeneficiario save(PersonaBeneficiario personaBeneficiario) {
        PersonaBeneficiarioEntity entity = mapper.toEntity(personaBeneficiario);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public void deleteByPersonaUniqueId(Long personaUniqueId) {
        jpaRepository.deleteByPersonaUniqueId(personaUniqueId);
    }

    @Override
    public Optional<PersonaBeneficiarioPersona> findPersonaByUniqueId(Long personaUniqueId) {
        try {
            var persona = getPersonaByUniqueIdUseCase.findByUniqueId(personaUniqueId);
            return Optional.of(new PersonaBeneficiarioPersona(
                    persona.getUniqueId(), persona.getPersonaId(), persona.getNumeroPrefijo(),
                    persona.getNumeroPosfijo(), persona.getDocumentoId(), persona.getApellido(),
                    persona.getNombre(), persona.getSexo(), persona.getPrimero(), persona.getCuit(),
                    persona.getCbu(), persona.getPassword(), persona.getHpum(), persona.getGuaraniPersona(),
                    persona.getApellido() + ", " + persona.getNombre()));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

}
