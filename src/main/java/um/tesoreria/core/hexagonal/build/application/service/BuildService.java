package um.tesoreria.core.hexagonal.build.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.build.application.exception.BuildException;
import um.tesoreria.core.hexagonal.build.domain.model.Build;
import um.tesoreria.core.hexagonal.build.domain.ports.in.CreateBuildUseCase;
import um.tesoreria.core.hexagonal.build.domain.ports.in.GetLastBuildUseCase;

@Service
@RequiredArgsConstructor
public class BuildService {

    private final GetLastBuildUseCase getLastBuildUseCase;
    private final CreateBuildUseCase createBuildUseCase;

    public Build findLast() {
        return getLastBuildUseCase.getLastBuild().orElseThrow(BuildException::new);
    }

    public Build add(Build build) {
        return createBuildUseCase.createBuild(build);
    }
}
