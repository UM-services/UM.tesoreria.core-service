package um.tesoreria.core.hexagonal.build.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.build.domain.ports.in.GetLastBuildUseCase;
import um.tesoreria.core.hexagonal.build.domain.ports.out.BuildRepository;
import um.tesoreria.core.hexagonal.build.domain.model.Build;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetLastBuildUseCaseImpl implements GetLastBuildUseCase {
    private final BuildRepository repository;

    @Override
    public Optional<Build> getLastBuild() {
        return repository.findTopByOrderByBuildDesc();
    }
}
