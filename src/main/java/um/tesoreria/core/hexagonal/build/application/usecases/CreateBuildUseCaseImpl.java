package um.tesoreria.core.hexagonal.build.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.build.domain.ports.in.CreateBuildUseCase;
import um.tesoreria.core.hexagonal.build.domain.ports.out.BuildRepository;
import um.tesoreria.core.hexagonal.build.domain.model.Build;

@Component
@RequiredArgsConstructor
public class CreateBuildUseCaseImpl implements CreateBuildUseCase {
    private final BuildRepository repository;

    @Override
    public Build createBuild(Build build) {
        return repository.save(build);
    }
}
