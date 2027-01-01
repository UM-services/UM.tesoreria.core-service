package um.tesoreria.core.hexagonal.personas.persona.domain.ports.out;

import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaEstadoTesoreria;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaLectivo;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaSetup;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

public interface PersonaReferenciaGateway {

    Optional<PersonaEstadoTesoreria> findTesoreriaEstado(Integer facultadId, BigDecimal personaId,
                                                         Integer documentoId);

    PersonaLectivo findLectivoByFecha(OffsetDateTime fecha);

    PersonaSetup findLastSetupOrFail();

    boolean esCarreraChequeraUnica(Integer facultadId, BigDecimal personaId, Integer documentoId);

}
