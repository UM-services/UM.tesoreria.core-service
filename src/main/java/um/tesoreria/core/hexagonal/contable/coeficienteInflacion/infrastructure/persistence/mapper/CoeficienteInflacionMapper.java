package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.persistence.entity.CoeficienteInflacionEntity;

@Component
public class CoeficienteInflacionMapper {

    public CoeficienteInflacion toDomain(CoeficienteInflacionEntity entity) {
        return CoeficienteInflacion.builder().coeficienteinflacionId(entity.getCoeficienteinflacionId())
                .anho(entity.getAnho()).mes(entity.getMes()).coeficiente(entity.getCoeficiente())
                .created(entity.getCreated()).updated(entity.getUpdated()).build();
    }

    public CoeficienteInflacionEntity toEntity(CoeficienteInflacion domain) {
        return CoeficienteInflacionEntity.builder().coeficienteinflacionId(domain.getCoeficienteinflacionId())
                .anho(domain.getAnho()).mes(domain.getMes()).coeficiente(domain.getCoeficiente()).build();
    }

}
