package um.tesoreria.core.hexagonal.contable.ejercicio.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.model.Ejercicio;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.FindAllEjercicioUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.out.EjercicioRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FindAllEjercicioUseCaseImpl implements FindAllEjercicioUseCase {

    private final EjercicioRepository ejercicioRepository;

    @Override
    public List<Ejercicio> findAll() {
        return ejercicioRepository.findAll();
    }
}
