package um.tesoreria.core.hexagonal.academico.materia.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.materia.domain.model.Materia;
import um.tesoreria.core.hexagonal.academico.materia.domain.ports.in.GetMateriaByUniqueUseCase;
import um.tesoreria.core.hexagonal.academico.materia.domain.ports.out.MateriaRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetMateriaByUniqueUseCaseImpl implements GetMateriaByUniqueUseCase {

    private final MateriaRepository repository;

    @Override
    public Optional<Materia> getByUnique(Integer facultadId, Integer planId, String materiaId) {
        return repository.findByFacultadIdAndPlanIdAndMateriaId(facultadId, planId, materiaId);
    }
}
