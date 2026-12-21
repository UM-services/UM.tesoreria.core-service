package um.tesoreria.core.hexagonal.contable.ejercicio.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.ejercicio.application.exception.EjercicioNoEncontradoException;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.model.Ejercicio;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.AsientoInflacionEjercicioUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByIdUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.UpdateEjercicioUseCase;

@Component
@RequiredArgsConstructor
public class AsientoInflacionEjercicioUseCaseImpl implements AsientoInflacionEjercicioUseCase {

    private final GetEjercicioByIdUseCase getEjercicioByIdUseCase;
    private final UpdateEjercicioUseCase updateEjercicioUseCase;

    @Override
    public Ejercicio getEjercicioById(Integer ejercicioId) {
        return getEjercicioByIdUseCase.getEjercicioById(ejercicioId)
                .orElseThrow(() -> new EjercicioNoEncontradoException(ejercicioId));
    }

    @Override
    public void updateOrdenContableResultado(Integer ejercicioId, Integer orden) {
        updateEjercicioUseCase.updateEjercicio(ejercicioId,
                Ejercicio.builder().ordenContableResultado(orden).build());
    }

    @Override
    public void updateOrdenContableBienesUso(Integer ejercicioId, Integer orden) {
        updateEjercicioUseCase.updateEjercicio(ejercicioId,
                Ejercicio.builder().ordenContableBienesUso(orden).build());
    }
}
