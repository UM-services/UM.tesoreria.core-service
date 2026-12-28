package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.exception.CoeficienteInflacionException;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacionValor;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in.CoeficienteInflacionAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in.CoeficienteInflacionUseCase;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CoeficienteInflacionAsientoUseCaseImpl implements CoeficienteInflacionAsientoUseCase {

    private final CoeficienteInflacionUseCase useCase;

    @Override
    public Optional<CoeficienteInflacionValor> findCoeficiente(Integer anho, Integer mes) {
        try {
            CoeficienteInflacion encontrado = useCase.findByUnique(anho, mes);
            return Optional.of(new CoeficienteInflacionValor(encontrado.getCoeficienteinflacionId(),
                    encontrado.getAnho(), encontrado.getMes(), encontrado.getCoeficiente()));
        } catch (CoeficienteInflacionException e) {
            return Optional.empty();
        }
    }

    @Override
    public void saveCoeficiente(Long coeficienteinflacionId, Integer anho, Integer mes, BigDecimal coeficiente) {
        if (coeficienteinflacionId != null) {
            useCase.update(CoeficienteInflacion.builder().coeficienteinflacionId(coeficienteinflacionId)
                    .anho(anho).mes(mes).coeficiente(coeficiente).build(), coeficienteinflacionId);
        } else {
            useCase.add(CoeficienteInflacion.builder().anho(anho).mes(mes).coeficiente(coeficiente).build());
        }
    }
}
