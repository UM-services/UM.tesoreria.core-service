package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratadoPersona;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.entity.ContratadoPersonaEntity;

@Component
public class ContratadoPersonaMapper {

    public ContratadoPersona toDomain(ContratadoPersonaEntity entity) {
        if (entity == null) return null;
        return ContratadoPersona.builder()
                .uniqueId(entity.getUniqueId())
                .personaId(entity.getPersonaId())
                .documentoId(entity.getDocumentoId())
                .apellido(entity.getApellido())
                .nombre(entity.getNombre())
                .cuit(entity.getCuit())
                .build();
    }

}
