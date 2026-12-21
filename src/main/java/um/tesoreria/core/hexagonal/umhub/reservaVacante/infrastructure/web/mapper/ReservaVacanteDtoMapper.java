package um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.web.mapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.SolicitudReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacanteGateway;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.web.dto.ReservaVacanteRequest;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.web.dto.ReservaVacanteResponse;

@Component
@Slf4j
@RequiredArgsConstructor
public class ReservaVacanteDtoMapper {

    private final ReservaVacanteGateway gateway;

    public SolicitudReservaVacante toSolicitud(ReservaVacanteRequest request) {
        if (request == null) return null;
        return new SolicitudReservaVacante(
                request.getTipoDocumento(),
                request.getNumeroDocumento(),
                request.getNombre(),
                request.getApellido(),
                request.getEmail(),
                request.getCampanhaId(),
                request.getImporte());
    }

    public ReservaVacanteResponse toResponse(ReservaVacante domain) {
        log.debug("Processing ReservaVacanteDtoMapper");
        if (domain == null) return null;
        var response = ReservaVacanteResponse.builder()
                .reservaVacanteId(domain.getReservaVacanteId())
                .tipoDocumento(domain.getPersona().getDocumentoId())
                .numeroDocumento(domain.getPersona().getPersonaId().toPlainString())
                .nombre(domain.getPersona().getNombre())
                .apellido(domain.getPersona().getApellido())
                .email(domain.getDomicilio().getEmailPersonal())
                .campanhaId(domain.getCampanhaId())
                .estado(domain.getEstado())
                .importe(domain.getImporte())
                .vencimiento(domain.getVencimiento())
                .initPoint(gateway.findInitPoint(domain.getReservaVacanteId()))
                .created(domain.getCreated())
                .updated(domain.getUpdated())
                .build();
        log.debug("response -> {}", response.jsonify());
        return response;
    }
}
