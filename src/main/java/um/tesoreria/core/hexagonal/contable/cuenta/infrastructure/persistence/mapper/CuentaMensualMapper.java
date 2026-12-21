package um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.CuentaMensual;
import um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.entity.CuentaMensualEntity;

@Component
public class CuentaMensualMapper {
    public CuentaMensual toDomain(CuentaMensualEntity entity) {
        if (entity == null) return null;
        return CuentaMensual.builder()
                .cuenta(entity.getCuenta()).anho(entity.getAnho()).mes(entity.getMes())
                .nombre(entity.getNombre()).debe(entity.getDebe()).haber(entity.getHaber()).build();
    }
}
