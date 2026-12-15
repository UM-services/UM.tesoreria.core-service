package um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudor;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudorSolicitud;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.dto.HabilitacionDeudorRequest;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.dto.HabilitacionDeudorResponse;

@Component
public class HabilitacionDeudorDtoMapper {

    public HabilitacionDeudorSolicitud toSolicitud(HabilitacionDeudorRequest request) {
        if (request == null) return null;
        return new HabilitacionDeudorSolicitud(
                Boolean.TRUE.equals(request.manual()),
                request.fechaTope(),
                request.observaciones());
    }

    public HabilitacionDeudorResponse toResponse(HabilitacionDeudor domain) {
        if (domain == null) return null;
        return new HabilitacionDeudorResponse(
                domain.existe(),
                domain.tesoreriaEstadoId(),
                domain.deudaActual(),
                domain.manual(),
                domain.fechaTope(),
                domain.observaciones());
    }
}
