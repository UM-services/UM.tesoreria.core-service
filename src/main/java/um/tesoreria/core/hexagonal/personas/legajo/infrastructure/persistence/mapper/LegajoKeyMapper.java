package um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.legajo.domain.model.LegajoKey;
import um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.entity.LegajoKeyEntity;

@Component
public class LegajoKeyMapper {
    public LegajoKey toDomain(LegajoKeyEntity entity) {
        if (entity == null) return null;
        return LegajoKey.builder()
                .unified(entity.getUnified()).legajoId(entity.getLegajoId())
                .personaId(entity.getPersonaId()).documentoId(entity.getDocumentoId())
                .facultadId(entity.getFacultadId()).numerolegajo(entity.getNumerolegajo())
                .fecha(entity.getFecha()).lectivoId(entity.getLectivoId()).planId(entity.getPlanId())
                .carreraId(entity.getCarreraId()).tienecarrera(entity.getTienecarrera())
                .geograficaId(entity.getGeograficaId()).contrasenha(entity.getContrasenha())
                .intercambio(entity.getIntercambio()).created(entity.getCreated()).updated(entity.getUpdated())
                .build();
    }
}
