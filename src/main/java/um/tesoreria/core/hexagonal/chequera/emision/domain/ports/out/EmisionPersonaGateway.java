package um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.emision.domain.model.DeudaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.DomicilioEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.PersonaEmision;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Datos de persona, domicilio, deuda, usuarios y permisos que necesita la emisión. */
public interface EmisionPersonaGateway {

    PersonaEmision findPersona(BigDecimal personaId, Integer documentoId);

    DomicilioEmision findDomicilio(BigDecimal personaId, Integer documentoId);

    DeudaEmision deuda(BigDecimal personaId, Integer documentoId);

    Set<String> claves(Long usuarioId);

    String loginByUserId(Long usuarioId);

    String loginDisponible(String login);

    String nombreUsuario(String usuarioId);

    Map<String, PersonaEmision> personas(List<String> claves);

    Integer cursoInscripcion(Integer facultadId, BigDecimal personaId, Integer documentoId, Integer lectivoId);
}
