package um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadPersona;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.entity.FacultadPersonaEntity;

@Component
public class FacultadPersonaMapper {

    public FacultadPersona toDomain(FacultadPersonaEntity entity) {
        if (entity == null) {
            return null;
        }
        return FacultadPersona.builder()
                .chequeraId(entity.getChequeraId())
                .facultadId(entity.getFacultadId())
                .nombre(entity.getNombre())
                .codigoempresa(entity.getCodigoempresa())
                .server(entity.getServer())
                .dbadm(entity.getDbadm())
                .dsn(entity.getDsn())
                .cuentacontable(entity.getCuentacontable())
                .apiserver(entity.getApiserver())
                .apiport(entity.getApiport())
                .personaId(entity.getPersonaId())
                .documentoId(entity.getDocumentoId())
                .lectivoId(entity.getLectivoId())
                .build();
    }
}
