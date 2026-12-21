package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.exception.CoeficienteInflacionNoEncontradoException;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in.FindCoeficienteInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.out.CoeficienteInflacionRepository;

@Component
@RequiredArgsConstructor
public class FindCoeficienteInflacionUseCaseImpl implements FindCoeficienteInflacionUseCase {

    private final CoeficienteInflacionRepository repository;

    @Override
    public CoeficienteInflacion findByUnique(Integer anho, Integer mes) {
        return repository.findByUnique(anho, mes)
                .orElseThrow(() -> new CoeficienteInflacionNoEncontradoException(anho, mes));
    }
}