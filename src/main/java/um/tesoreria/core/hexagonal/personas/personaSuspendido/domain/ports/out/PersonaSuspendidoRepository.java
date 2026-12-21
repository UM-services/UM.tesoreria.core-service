package um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.ports.out;

import um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.model.PersonaSuspendido;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PersonaSuspendidoRepository {

    List<PersonaSuspendido> findAllByFacultadIdAndGeograficaId(Integer facultadId, Integer geograficaId);

    Optional<PersonaSuspendido> findByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId);

    Optional<PersonaSuspendido> findByPersonaSuspendidoId(Long personaSuspendidoId);

    PersonaSuspendido save(PersonaSuspendido personaSuspendido);

    void deleteByPersonaSuspendidoId(Long personaSuspendidoId);

}
