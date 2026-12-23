package um.tesoreria.core.hexagonal.contratos.categoriaContratado.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.model.CategoriaContratado;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.infrastructure.persistence.entity.CategoriaContratadoEntity;

@Component
public class CategoriaContratadoMapper {

    public CategoriaContratado toDomain(CategoriaContratadoEntity entity) {
        if (entity == null) return null;
        return CategoriaContratado.builder()
                .categoriaId(entity.getCategoriaId())
                .nombre(entity.getNombre())
                .importe(entity.getImporte())
                .build();
    }

    public CategoriaContratadoEntity toEntity(CategoriaContratado domain) {
        if (domain == null) return null;
        CategoriaContratadoEntity entity = new CategoriaContratadoEntity();
        entity.setCategoriaId(domain.getCategoriaId());
        entity.setNombre(domain.getNombre());
        entity.setImporte(domain.getImporte());
        return entity;
    }
}
