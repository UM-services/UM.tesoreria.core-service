package um.tesoreria.core.hexagonal.build.domain.ports.in;

import um.tesoreria.core.hexagonal.build.domain.model.Build;

public interface CreateBuildUseCase {
    Build createBuild(Build build);
}
