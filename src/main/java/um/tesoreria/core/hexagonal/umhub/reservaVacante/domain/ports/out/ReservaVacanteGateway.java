package um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out;

import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.CampanhaReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.DomicilioReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.PersonaReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface ReservaVacanteGateway {
    Optional<PersonaReserva> findPersona(BigDecimal personaId, Integer documentoId);

    PersonaReserva savePersona(PersonaReserva persona);

    Optional<DomicilioReserva> findDomicilio(BigDecimal personaId, Integer documentoId);

    DomicilioReserva saveDomicilio(DomicilioReserva domicilio);

    Optional<CampanhaReserva> findCampanha(UUID campanhaId);

    PersonaReserva findPersonaByUniqueId(Long uniqueId);

    DomicilioReserva findDomicilioByUnique(BigDecimal personaId, Integer documentoId);


    String findInitPoint(UUID reservaVacanteId);
}
