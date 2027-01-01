package um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivo;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.entity.FacultadLectivoEntity;

@Component
public class FacultadLectivoMapper {

    public FacultadLectivo toDomain(FacultadLectivoEntity entity) {
        if (entity == null) {
            return null;
        }
        return FacultadLectivo.builder()
                .unified(entity.getUnified())
                .facultadId(entity.getFacultadId())
                .nombre(entity.getNombre())
                .codigoempresa(entity.getCodigoempresa())
                .server(entity.getServer())
                .dbadm(entity.getDbadm())
                .dsn(entity.getDsn())
                .cuentacontable(entity.getCuentacontable())
                .apiserver(entity.getApiserver())
                .apiport(entity.getApiport())
                .lectivoId(entity.getLectivoId())
                .build();
    }
}
