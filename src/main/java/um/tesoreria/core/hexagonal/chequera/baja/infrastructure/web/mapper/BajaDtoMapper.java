package um.tesoreria.core.hexagonal.chequera.baja.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.Baja;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.web.dto.BajaRequest;

@Component
public class BajaDtoMapper {

    public Baja toDomain(BajaRequest request) {
        if (request == null) return null;
        return Baja.builder()
                .bajaId(request.getBajaId())
                .facultadId(request.getFacultadId())
                .tipoChequeraId(request.getTipoChequeraId())
                .chequeraSerieId(request.getChequeraSerieId())
                .chequeraId(request.getChequeraId())
                .lectivoId(request.getLectivoId())
                .personaId(request.getPersonaId())
                .documentoId(request.getDocumentoId())
                .fecha(request.getFecha())
                .observaciones(request.getObservaciones())
                .egresado(request.getEgresado() == null ? (byte) 0 : request.getEgresado())
                .created(request.getCreated())
                .updated(request.getUpdated())
                .build();
    }

}
