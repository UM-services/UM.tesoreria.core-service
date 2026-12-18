package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in.SaveCoeficienteInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.out.CoeficienteInflacionRepository;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class SaveCoeficienteInflacionUseCaseImpl implements SaveCoeficienteInflacionUseCase {

    private static final int ANHO_MINIMO = 1000;
    private static final int ANHO_MAXIMO = 9999;

    private final CoeficienteInflacionRepository repository;

    @Override
    public CoeficienteInflacion guardar(Integer anho, Integer mes, BigDecimal coeficiente) {
        if (anho == null || anho < ANHO_MINIMO || anho > ANHO_MAXIMO) {
            throw new IllegalArgumentException("El año debe tener cuatro dígitos");
        }
        if (mes == null || mes < 1 || mes > 12) {
            throw new IllegalArgumentException("El mes debe estar entre 1 y 12");
        }
        if (coeficiente == null || coeficiente.signum() <= 0) {
            throw new IllegalArgumentException("El coeficiente debe ser mayor a 0");
        }
        CoeficienteInflacion actual = repository.findByUnique(anho, mes)
                .orElseGet(() -> CoeficienteInflacion.builder().anho(anho).mes(mes).build());
        actual.setCoeficiente(coeficiente);
        return repository.save(actual);
    }
}