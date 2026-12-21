package um.tesoreria.core.hexagonal.contable.ejercicio.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.model.Ejercicio;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByIdUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.out.EjercicioRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetEjercicioByIdUseCaseImpl implements GetEjercicioByIdUseCase {

    private final EjercicioRepository ejercicioRepository;

    @Override
    public Optional<Ejercicio> getEjercicioById(Integer ejercicioId) {
        return ejercicioRepository.findByEjercicioId(ejercicioId);
    }
}
