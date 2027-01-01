package um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out;

import java.math.BigDecimal;
import java.util.Optional;

public interface DomicilioPagadorGateway {

    Optional<String> findEmailPagador(Integer facultadId, BigDecimal personaId, Integer documentoId, Integer lectivoId);

}
