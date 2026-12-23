package um.tesoreria.core.hexagonal.umhub.reservaVacante.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.application.exception.ReservaVacanteException;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.DomicilioReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.PersonaReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.in.FindReservaVacanteUseCase;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacanteGateway;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacanteRepository;

import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class FindReservaVacanteUseCaseImpl implements FindReservaVacanteUseCase {

    private final ReservaVacanteRepository repository;
    private final ReservaVacanteGateway gateway;

    @Override
    public ReservaVacante findByReservaVacanteId(UUID reservaVacanteId) {
        log.debug("Finding ReservaVacante by ID: {}", reservaVacanteId);
        ReservaVacante reservaVacante = repository.findByReservaVacanteId(reservaVacanteId)
                .orElseThrow(() -> new ReservaVacanteException(reservaVacanteId));
        PersonaReserva persona = gateway.findPersonaByUniqueId(reservaVacante.getPersonaUniqueId());
        reservaVacante.setPersona(persona);
        DomicilioReserva domicilio = gateway.findDomicilioByUnique(persona.getPersonaId(), persona.getDocumentoId());
        reservaVacante.setDomicilio(domicilio);
        return reservaVacante;
    }
}
