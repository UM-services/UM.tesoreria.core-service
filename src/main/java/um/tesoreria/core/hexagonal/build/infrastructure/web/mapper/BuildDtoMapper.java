package um.tesoreria.core.hexagonal.build.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.build.domain.model.Build;
import um.tesoreria.core.hexagonal.build.infrastructure.web.dto.BuildResponse;

@Component
public class BuildDtoMapper {

    public BuildResponse toResponse(Build domain) {
        if (domain == null) return null;
        return BuildResponse.builder()
                .build(domain.getBuild())
                .build();
    }
}
