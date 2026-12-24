package um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.ports.out;

import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.PersonalesDomicilio;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.PersonalesPersona;

import java.math.BigDecimal;
import java.util.Optional;

public interface AlumnoGuaraniGateway {

    Integer findDocumentoIdByGuaraniTipoDocumento(Integer guaraniTipoDocumento);

    Optional<PersonalesPersona> findPersonaByUnique(BigDecimal personaId, Integer documentoId);

    PersonalesPersona savePersona(PersonalesPersona persona);

    Optional<PersonalesDomicilio> findDomicilioByUnique(BigDecimal personaId, Integer documentoId);

    PersonalesDomicilio saveDomicilio(PersonalesDomicilio domicilio);

}
