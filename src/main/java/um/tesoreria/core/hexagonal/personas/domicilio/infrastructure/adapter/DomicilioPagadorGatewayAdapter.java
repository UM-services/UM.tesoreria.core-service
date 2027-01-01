package um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.DomicilioPagadorGateway;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetInscripcionFullUseCase;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DomicilioPagadorGatewayAdapter implements DomicilioPagadorGateway {

    private final GetInscripcionFullUseCase getInscripcionFullUseCase;

    @Override
    public Optional<String> findEmailPagador(Integer facultadId, BigDecimal personaId, Integer documentoId,
                                             Integer lectivoId) {
        var inscripcion = getInscripcionFullUseCase.findInscripcionFull(facultadId, personaId, documentoId,
                lectivoId);
        if (inscripcion == null || inscripcion.getDomicilioPago() == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(inscripcion.getDomicilioPago().getEmailPersonal());
    }

}
