package um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.Baja;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.entity.BajaEntity;

@Component
public class BajaMapper {

    public Baja toDomain(BajaEntity entity) {
        if (entity == null) return null;
        return Baja.builder()
                .bajaId(entity.getBajaId())
                .facultadId(entity.getFacultadId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .chequeraSerieId(entity.getChequeraSerieId())
                .chequeraId(entity.getChequeraId())
                .lectivoId(entity.getLectivoId())
                .personaId(entity.getPersonaId())
                .documentoId(entity.getDocumentoId())
                .fecha(entity.getFecha())
                .observaciones(entity.getObservaciones())
                .egresado(entity.getEgresado())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public BajaEntity toEntity(Baja domain) {
        if (domain == null) return null;
        BajaEntity entity = BajaEntity.builder()
                .bajaId(domain.getBajaId())
                .facultadId(domain.getFacultadId())
                .tipoChequeraId(domain.getTipoChequeraId())
                .chequeraSerieId(domain.getChequeraSerieId())
                .chequeraId(domain.getChequeraId())
                .lectivoId(domain.getLectivoId())
                .personaId(domain.getPersonaId())
                .documentoId(domain.getDocumentoId())
                .fecha(domain.getFecha())
                .observaciones(domain.getObservaciones())
                .egresado(domain.getEgresado() == null ? (byte) 0 : domain.getEgresado())
                .build();
        entity.setCreated(domain.getCreated());
        entity.setUpdated(domain.getUpdated());
        return entity;
    }

}
