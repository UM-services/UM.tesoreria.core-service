package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.SavePersonaUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.SpoterPersonaUseCase;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class SpoterPersonaUseCaseImpl implements SpoterPersonaUseCase {
    private final GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;
    private final SavePersonaUseCase savePersonaUseCase;

    @Override
    public void ensurePersona(BigDecimal personaId, Integer documentoId, String apellido, String nombre) {
        try {
            getPersonaByUniqueUseCase.findByUnique(personaId, documentoId);
        } catch (RuntimeException e) {
            savePersonaUseCase.create(Persona.builder().personaId(personaId).documentoId(documentoId)
                    .apellido(apellido).nombre(nombre).sexo("").primero((byte) 0).cuit("").cbu("")
                    .password("").hpum((byte) 0).numeroPrefijo("").numeroPosfijo("").build());
        }
    }
}
