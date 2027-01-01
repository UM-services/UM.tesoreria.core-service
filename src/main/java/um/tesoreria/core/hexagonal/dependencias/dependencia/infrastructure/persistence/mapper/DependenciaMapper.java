package um.tesoreria.core.hexagonal.dependencias.dependencia.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.dependencia.domain.model.Dependencia;
import um.tesoreria.core.hexagonal.dependencias.dependencia.infrastructure.persistence.entity.DependenciaEntity;

@Component
public class DependenciaMapper {

    public Dependencia toDomain(DependenciaEntity entity) {
        if (entity == null) return null;
        return Dependencia.builder()
                .dependenciaId(entity.getDependenciaId())
                .nombre(entity.getNombre())
                .acronimo(entity.getAcronimo())
                .facultadId(entity.getFacultadId())
                .geograficaId(entity.getGeograficaId())
                .cuentaHonorariosPagar(entity.getCuentaHonorariosPagar())
                .build();
    }

    public DependenciaEntity toEntity(Dependencia domain) {
        if (domain == null) return null;
        DependenciaEntity.DependenciaEntityBuilder builder = DependenciaEntity.builder()
                .dependenciaId(domain.getDependenciaId())
                .facultadId(domain.getFacultadId())
                .geograficaId(domain.getGeograficaId())
                .cuentaHonorariosPagar(domain.getCuentaHonorariosPagar());

        if (domain.getNombre() != null) builder.nombre(domain.getNombre());
        if (domain.getAcronimo() != null) builder.acronimo(domain.getAcronimo());

        return builder.build();
    }
}
