package um.tesoreria.core.hexagonal.contable.ingresoPeriodo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.ingresoPeriodo.domain.model.IngresoPeriodo;
import um.tesoreria.core.hexagonal.contable.ingresoPeriodo.infrastructure.persistence.entity.IngresoPeriodoEntity;

@Component
public class IngresoPeriodoMapper {
    public IngresoPeriodo toDomain(IngresoPeriodoEntity entity) {
        if (entity == null) return null;
        return IngresoPeriodo.builder()
                .facultadId(entity.getFacultadId()).geograficaId(entity.getGeograficaId())
                .tipopagoId(entity.getTipopagoId()).mes(entity.getMes()).anho(entity.getAnho())
                .cantidad(entity.getCantidad()).total(entity.getTotal()).build();
    }
}
