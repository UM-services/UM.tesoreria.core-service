package um.tesoreria.core.hexagonal.personas.domicilio.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetDomicilioWithPagadorUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.DomicilioPagadorGateway;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.DomicilioRepository;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class GetDomicilioWithPagadorUseCaseImpl implements GetDomicilioWithPagadorUseCase {

    private final DomicilioRepository repository;
    private final DomicilioPagadorGateway pagadorGateway;

    @Override
    public Domicilio getDomicilioWithPagador(Integer facultadId, BigDecimal personaId, Integer documentoId, Integer lectivoId) {
        var emailPagador = pagadorGateway.findEmailPagador(facultadId, personaId, documentoId, lectivoId);
        Domicilio domicilio = repository.findByUnique(personaId, documentoId)
                .orElseThrow(() -> new RuntimeException("Cannot find Domicilio " + personaId + "/" + documentoId));
        emailPagador.filter(email -> !email.isEmpty()).ifPresent(domicilio::setEmailPagador);
        return domicilio;
    }
}
