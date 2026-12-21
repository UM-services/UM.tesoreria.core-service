package um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.model.PersonaBeneficiario;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.model.PersonaBeneficiarioPersona;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.web.dto.PersonaBeneficiarioPersonaResponse;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.web.dto.PersonaBeneficiarioRequest;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.web.dto.PersonaBeneficiarioResponse;

@Component
public class PersonaBeneficiarioDtoMapper {

    public PersonaBeneficiario toDomain(PersonaBeneficiarioRequest request) {
        return PersonaBeneficiario.builder()
                .personaBeneficiarioId(request.personaBeneficiarioId())
                .personaUniqueId(request.personaUniqueId())
                .documento(request.documento())
                .apellidoNombre(request.apellidoNombre() == null ? "" : request.apellidoNombre())
                .cuit(request.cuit())
                .cbu(request.cbu())
                .build();
    }

    public PersonaBeneficiarioResponse toResponse(PersonaBeneficiario domain) {
        return new PersonaBeneficiarioResponse(
                domain.getPersonaBeneficiarioId(),
                domain.getPersonaUniqueId(),
                domain.getDocumento(),
                domain.getApellidoNombre(),
                domain.getCuit(),
                domain.getCbu(),
                domain.getCreated(),
                domain.getUpdated(),
                toPersonaResponse(domain.getPersona()));
    }

    private PersonaBeneficiarioPersonaResponse toPersonaResponse(PersonaBeneficiarioPersona persona) {
        if (persona == null) {
            return null;
        }
        return new PersonaBeneficiarioPersonaResponse(persona.uniqueId(), persona.personaId(),
                persona.numeroPrefijo(), persona.numeroPosfijo(), persona.documentoId(), persona.apellido(),
                persona.nombre(), persona.sexo(), persona.primero(), persona.cuit(), persona.cbu(),
                persona.password(), persona.hpum(), persona.guaraniPersona(), persona.apellidoNombre());
    }

}
