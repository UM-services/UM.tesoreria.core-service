package um.tesoreria.core.hexagonal.build.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.build.domain.model.Build;
import um.tesoreria.core.hexagonal.build.infrastructure.persistence.entity.BuildEntity;

@Component
public class BuildMapper {

    public Build toDomain(BuildEntity entity) {
        if (entity == null) return null;
        return Build.builder()
                .build(entity.getBuild())
                .build();
    }

    public BuildEntity toEntity(Build domain) {
        if (domain == null) return null;
        BuildEntity entity = new BuildEntity();
        entity.setBuild(domain.getBuild());
        return entity;
    }
}
