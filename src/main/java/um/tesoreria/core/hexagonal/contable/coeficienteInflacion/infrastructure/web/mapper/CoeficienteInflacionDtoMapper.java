package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.dto.CoeficienteInflacionRequest;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.dto.CoeficienteInflacionResponse;

@Component
public class CoeficienteInflacionDtoMapper {

    public CoeficienteInflacion toDomain(CoeficienteInflacionRequest request) {
        return CoeficienteInflacion.builder().coeficienteinflacionId(request.coeficienteinflacionId())
                .anho(request.anho()).mes(request.mes()).coeficiente(request.coeficiente()).build();
    }

    public CoeficienteInflacionResponse toResponse(CoeficienteInflacion domain) {
        return new CoeficienteInflacionResponse(domain.getCoeficienteinflacionId(), domain.getAnho(),
                domain.getMes(), domain.getCoeficiente(), domain.getCreated(), domain.getUpdated());
    }

}
