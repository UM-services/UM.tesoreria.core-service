package um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.DomicilioKey;
import um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.persistence.entity.DomicilioKeyEntity;

@Component
public class DomicilioKeyMapper {
    public DomicilioKey toDomain(DomicilioKeyEntity entity) {
        if (entity == null) return null;
        return DomicilioKey.builder()
                .unified(entity.getUnified()).domicilioId(entity.getDomicilioId())
                .personaId(entity.getPersonaId()).documentoId(entity.getDocumentoId())
                .fecha(entity.getFecha()).calle(entity.getCalle()).puerta(entity.getPuerta())
                .piso(entity.getPiso()).dpto(entity.getDpto()).telefono(entity.getTelefono())
                .movil(entity.getMovil()).observaciones(entity.getObservaciones())
                .codigoPostal(entity.getCodigoPostal()).facultadId(entity.getFacultadId())
                .provinciaId(entity.getProvinciaId()).localidadId(entity.getLocalidadId())
                .emailPersonal(entity.getEmailPersonal()).emailInstitucional(entity.getEmailInstitucional())
                .laboral(entity.getLaboral()).created(entity.getCreated()).updated(entity.getUpdated())
                .build();
    }
}
