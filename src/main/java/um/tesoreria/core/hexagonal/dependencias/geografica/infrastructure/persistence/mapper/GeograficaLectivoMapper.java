package um.tesoreria.core.hexagonal.dependencias.geografica.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.GeograficaLectivo;
import um.tesoreria.core.hexagonal.dependencias.geografica.infrastructure.persistence.entity.GeograficaLectivoEntity;

@Component
public class GeograficaLectivoMapper {

    public GeograficaLectivo toDomain(GeograficaLectivoEntity entity) {
        if (entity == null) {
            return null;
        }
        return GeograficaLectivo.builder()
                .unified(entity.getUnified())
                .geograficaId(entity.getGeograficaId())
                .nombre(entity.getNombre())
                .sinchequera(entity.getSinchequera())
                .lectivoId(entity.getLectivoId())
                .build();
    }
}
