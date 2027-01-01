package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.CreatePersonaReservaVacanteUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.SavePersonaUseCase;

@Component
@RequiredArgsConstructor
public class CreatePersonaReservaVacanteUseCaseImpl implements CreatePersonaReservaVacanteUseCase {

    private final SavePersonaUseCase savePersonaUseCase;

    @Override
    public Persona create(Request request) {
        return savePersonaUseCase.create(Persona.builder()
                .personaId(request.personaId())
                .documentoId(request.documentoId())
                .apellido(request.apellido())
                .nombre(request.nombre())
                .cbu("")
                .cuit("")
                .hpum((byte) 0)
                .primero((byte) 0)
                .sexo("")
                .build());
    }
}
