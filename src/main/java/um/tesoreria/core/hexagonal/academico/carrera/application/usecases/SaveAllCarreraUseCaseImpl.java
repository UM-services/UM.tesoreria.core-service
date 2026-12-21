package um.tesoreria.core.hexagonal.academico.carrera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.SaveAllCarreraUseCase;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.out.CarreraRepository;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SaveAllCarreraUseCaseImpl implements SaveAllCarreraUseCase {
    private final CarreraRepository repository;

    @Override
    public List<Carrera> saveAllCarrera(List<Carrera> carreras) {
        return repository.saveAll(carreras);
    }
}
