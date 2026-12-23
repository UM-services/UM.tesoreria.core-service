package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.ChequeraMessageCheck;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.persistence.entity.ChequeraMessageCheckEntity;

@Component
public class ChequeraMessageCheckMapper {

    public ChequeraMessageCheck toDomain(ChequeraMessageCheckEntity entity) {
        if (entity == null) return null;
        return ChequeraMessageCheck.builder()
                .chequeraMessageCheckId(entity.getChequeraMessageCheckId())
                .facultadId(entity.getFacultadId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .chequeraSerieId(entity.getChequeraSerieId())
                .payload(entity.getPayload())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public ChequeraMessageCheckEntity toEntity(ChequeraMessageCheck domain) {
        if (domain == null) return null;
        ChequeraMessageCheckEntity entity = new ChequeraMessageCheckEntity();
        entity.setChequeraMessageCheckId(domain.getChequeraMessageCheckId());
        entity.setFacultadId(domain.getFacultadId());
        entity.setTipoChequeraId(domain.getTipoChequeraId());
        entity.setChequeraSerieId(domain.getChequeraSerieId());
        entity.setPayload(domain.getPayload());
        entity.setCreated(domain.getCreated());
        entity.setUpdated(domain.getUpdated());
        return entity;
    }

}
