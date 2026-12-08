package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.ConsistenciaContexto;
import um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.dto.ConsistenciaContextoResponse;

@Component
public class ConsistenciaContextoDtoMapper {

    public ConsistenciaContextoResponse toResponse(ConsistenciaContexto domain) {
        if (domain == null) {
            return null;
        }
        return ConsistenciaContextoResponse.builder()
                .chequeraCuotaId(domain.getChequeraCuotaId())
                .cuotaKey(domain.getCuotaKey())
                .mercadoPagoContextId(domain.getMercadoPagoContextId())
                .preferenceId(domain.getPreferenceId())
                .initPoint(domain.getInitPoint())
                .consistente(domain.isConsistente())
                .actualizado(domain.isActualizado())
                .dryRun(domain.isDryRun())
                .contextosActivos(domain.getContextosActivos())
                .estado(domain.getEstado())
                .fechaVencimientoAntes(domain.getFechaVencimientoAntes())
                .fechaVencimientoDespues(domain.getFechaVencimientoDespues())
                .importeAntes(domain.getImporteAntes())
                .importeDespues(domain.getImporteDespues())
                .error(domain.getError())
                .build();
    }

}
