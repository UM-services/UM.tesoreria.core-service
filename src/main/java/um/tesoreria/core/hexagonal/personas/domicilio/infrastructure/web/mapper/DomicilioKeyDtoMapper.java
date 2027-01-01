package um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.DomicilioKey;
import um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.web.dto.DomicilioKeyResponse;

@Component
public class DomicilioKeyDtoMapper {
    public DomicilioKeyResponse toResponse(DomicilioKey domain) {
        if (domain == null) return null;
        return new DomicilioKeyResponse(domain.getUnified(), domain.getDomicilioId(), domain.getPersonaId(),
                domain.getDocumentoId(), domain.getFecha(), domain.getCalle(), domain.getPuerta(),
                domain.getPiso(), domain.getDpto(), domain.getTelefono(), domain.getMovil(),
                domain.getObservaciones(), domain.getCodigoPostal(), domain.getFacultadId(),
                domain.getProvinciaId(), domain.getLocalidadId(), domain.getEmailPersonal(),
                domain.getEmailInstitucional(), domain.getLaboral(), domain.getCreated(), domain.getUpdated());
    }
}
