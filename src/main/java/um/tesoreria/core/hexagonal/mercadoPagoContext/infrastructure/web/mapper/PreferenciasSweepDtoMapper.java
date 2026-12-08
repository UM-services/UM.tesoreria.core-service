package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.ResumenSweepPreferencias;
import um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.dto.PreferenciasSweepResponse;

@Component
public class PreferenciasSweepDtoMapper {

    public PreferenciasSweepResponse toResponse(ResumenSweepPreferencias domain) {
        if (domain == null) {
            return null;
        }
        return PreferenciasSweepResponse.builder()
                .dryRun(domain.dryRun())
                .procesadas(domain.procesadas())
                .creadas(domain.creadas())
                .actualizadas(domain.actualizadas())
                .consistentes(domain.consistentes())
                .omitidas(domain.omitidas())
                .errores(domain.errores())
                .motivoCorte(domain.motivoCorte())
                .duracionMs(domain.duracionMs())
                .build();
    }

}
