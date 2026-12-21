package um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivoSede;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.entity.FacultadLectivoSedeEntity;

@Component
public class FacultadLectivoSedeMapper {

    public FacultadLectivoSede toDomain(FacultadLectivoSedeEntity entity) {
        if (entity == null) {
            return null;
        }
        return FacultadLectivoSede.builder()
                .lectivoId(entity.getLectivoId())
                .geograficaId(entity.getGeograficaId())
                .facultadId(entity.getFacultadId())
                .nombre(entity.getNombre())
                .codigoempresa(entity.getCodigoempresa())
                .server(entity.getServer())
                .dbadm(entity.getDbadm())
                .dsn(entity.getDsn())
                .cuentacontable(entity.getCuentacontable())
                .build();
    }
}
