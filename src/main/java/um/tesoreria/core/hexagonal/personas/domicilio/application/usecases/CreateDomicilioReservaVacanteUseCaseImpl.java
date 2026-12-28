package um.tesoreria.core.hexagonal.personas.domicilio.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.CreateDomicilioReservaVacanteUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.CreateDomicilioUseCase;

import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class CreateDomicilioReservaVacanteUseCaseImpl implements CreateDomicilioReservaVacanteUseCase {

    private final CreateDomicilioUseCase createDomicilioUseCase;

    @Override
    public Domicilio create(Request request) {
        return createDomicilioUseCase.createDomicilio(Domicilio.builder()
                .personaId(request.personaId())
                .documentoId(request.documentoId())
                .fecha(OffsetDateTime.now())
                .emailPersonal(request.emailPersonal())
                .emailInstitucional("")
                .calle("")
                .puerta("")
                .codigoPostal("")
                .piso("")
                .dpto("")
                .laboral("")
                .telefono("")
                .movil("")
                .observaciones("")
                .build());
    }
}
