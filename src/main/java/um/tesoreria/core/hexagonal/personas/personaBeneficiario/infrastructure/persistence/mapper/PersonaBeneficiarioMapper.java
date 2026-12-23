package um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.model.PersonaBeneficiario;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.persistence.entity.PersonaBeneficiarioEntity;

@Component
public class PersonaBeneficiarioMapper {

    public PersonaBeneficiario toDomain(PersonaBeneficiarioEntity entity) {
        return PersonaBeneficiario.builder()
                .personaBeneficiarioId(entity.getPersonaBeneficiarioId())
                .personaUniqueId(entity.getPersonaUniqueId())
                .documento(entity.getDocumento())
                .apellidoNombre(entity.getApellidoNombre())
                .cuit(entity.getCuit())
                .cbu(entity.getCbu())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public PersonaBeneficiarioEntity toEntity(PersonaBeneficiario domain) {
        return PersonaBeneficiarioEntity.builder()
                .personaBeneficiarioId(domain.getPersonaBeneficiarioId())
                .personaUniqueId(domain.getPersonaUniqueId())
                .documento(domain.getDocumento())
                .apellidoNombre(domain.getApellidoNombre() == null ? "" : domain.getApellidoNombre())
                .cuit(domain.getCuit())
                .cbu(domain.getCbu())
                .build();
    }

}
