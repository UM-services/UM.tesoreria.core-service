package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.dto.CoeficienteInflacionResponse;

@Component
public class CoeficienteInflacionDtoMapper {

    public CoeficienteInflacionResponse toResponse(CoeficienteInflacion coeficiente) {
        return new CoeficienteInflacionResponse(coeficiente.getCoeficienteinflacionId(), coeficiente.getAnho(),
                coeficiente.getMes(), coeficiente.getCoeficiente());
    }
}