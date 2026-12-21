package um.tesoreria.core.hexagonal.contable.ejercicio.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.model.Ejercicio;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetLastEjercicioUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.out.EjercicioRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetLastEjercicioUseCaseImpl implements GetLastEjercicioUseCase {

    private final EjercicioRepository ejercicioRepository;

    @Override
    public Optional<Ejercicio> getLastEjercicio() {
        return ejercicioRepository.findLast();
    }
}
