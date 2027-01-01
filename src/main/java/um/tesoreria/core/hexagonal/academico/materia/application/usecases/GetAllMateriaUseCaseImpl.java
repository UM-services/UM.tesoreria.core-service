package um.tesoreria.core.hexagonal.academico.materia.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.materia.domain.model.Materia;
import um.tesoreria.core.hexagonal.academico.materia.domain.ports.in.GetAllMateriaUseCase;
import um.tesoreria.core.hexagonal.academico.materia.domain.ports.out.MateriaRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAllMateriaUseCaseImpl implements GetAllMateriaUseCase {

    private final MateriaRepository repository;

    @Override
    public List<Materia> getAll() {
        return repository.findAll();
    }
}
