package um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.ports.in;

import um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.model.PersonaSuspendido;

import java.math.BigDecimal;
import java.util.List;

public interface PersonaSuspendidoUseCase {

    List<PersonaSuspendido> findAllBySede(Integer facultadId, Integer geograficaId);

    PersonaSuspendido findByPersonaSuspendidoId(Long personaSuspendidoId);

    PersonaSuspendido findByUnique(BigDecimal personaId, Integer documentoId);

    PersonaSuspendido add(PersonaSuspendido personaSuspendido);

    PersonaSuspendido update(PersonaSuspendido newPersonaSuspendido, Long personaSuspendidoId);

    void delete(Long personaSuspendidoId);

}
