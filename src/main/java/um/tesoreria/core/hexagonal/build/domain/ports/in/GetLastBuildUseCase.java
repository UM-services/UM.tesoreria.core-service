package um.tesoreria.core.hexagonal.build.domain.ports.in;

import um.tesoreria.core.hexagonal.build.domain.model.Build;
import java.util.Optional;

public interface GetLastBuildUseCase {
    Optional<Build> getLastBuild();
}
