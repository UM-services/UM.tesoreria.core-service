package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaInscripcionFull;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetInscripcionFullUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaFacultadGateway;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class GetInscripcionFullUseCaseImpl implements GetInscripcionFullUseCase {

    private final PersonaFacultadGateway personaFacultadGateway;

    @Override
    public PersonaInscripcionFull findInscripcionFull(Integer facultadId, BigDecimal personaId, Integer documentoId,
                                                      Integer lectivoId) {
        return personaFacultadGateway.findInscripcionFull(facultadId, personaId, documentoId, lectivoId);
    }
}
