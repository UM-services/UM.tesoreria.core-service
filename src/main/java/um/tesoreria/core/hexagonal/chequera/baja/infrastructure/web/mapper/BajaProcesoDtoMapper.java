package um.tesoreria.core.hexagonal.chequera.baja.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.BajaProceso;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.web.dto.BajaProcesoRequest;

@Component
public class BajaProcesoDtoMapper {
    public BajaProceso toDomain(BajaProcesoRequest request) {
        if (request == null) return null;
        return BajaProceso.builder()
                .bajaId(request.bajaId()).facultadId(request.facultadId())
                .tipoChequeraId(request.tipoChequeraId()).chequeraSerieId(request.chequeraSerieId())
                .chequeraId(request.chequeraId()).lectivoId(request.lectivoId())
                .personaId(request.personaId()).documentoId(request.documentoId())
                .fecha(request.fecha()).observaciones(request.observaciones())
                .egresado(request.egresado()).build();
    }
}
