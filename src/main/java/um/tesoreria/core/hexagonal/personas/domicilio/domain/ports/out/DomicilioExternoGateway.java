package um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out;

import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;

import java.math.BigDecimal;
import java.util.Optional;

public interface DomicilioExternoGateway {

    Optional<Domicilio> findByUnique(Integer facultadId, BigDecimal personaId, Integer documentoId);

}
