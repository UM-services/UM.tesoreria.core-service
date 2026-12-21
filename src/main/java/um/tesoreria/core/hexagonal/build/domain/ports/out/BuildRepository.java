package um.tesoreria.core.hexagonal.build.domain.ports.out;

import um.tesoreria.core.hexagonal.build.domain.model.Build;
import java.util.List;
import java.util.Optional;

public interface BuildRepository {
    Optional<Build> findTopByOrderByBuildDesc();
    Build save(Build build);
}
