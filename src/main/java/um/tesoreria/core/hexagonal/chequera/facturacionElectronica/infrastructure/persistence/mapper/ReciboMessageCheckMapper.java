package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.ReciboMessageCheck;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.entity.ReciboMessageCheckEntity;

@Component
public class ReciboMessageCheckMapper {

    public ReciboMessageCheck toDomain(ReciboMessageCheckEntity entity) {
        if (entity == null) return null;
        return ReciboMessageCheck.builder()
                .reciboMessageCheckId(entity.getReciboMessageCheckId())
                .facturacionElectronicaId(entity.getFacturacionElectronicaId())
                .chequeraPagoId(entity.getChequeraPagoId())
                .facultadId(entity.getFacultadId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .chequeraSerieId(entity.getChequeraSerieId())
                .productoId(entity.getProductoId())
                .alternativaId(entity.getAlternativaId())
                .cuotaId(entity.getCuotaId())
                .payload(entity.getPayload())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public ReciboMessageCheckEntity toEntity(ReciboMessageCheck domain) {
        if (domain == null) return null;
        ReciboMessageCheckEntity entity = new ReciboMessageCheckEntity();
        entity.setReciboMessageCheckId(domain.getReciboMessageCheckId());
        entity.setFacturacionElectronicaId(domain.getFacturacionElectronicaId());
        entity.setChequeraPagoId(domain.getChequeraPagoId());
        entity.setFacultadId(domain.getFacultadId());
        entity.setTipoChequeraId(domain.getTipoChequeraId());
        entity.setChequeraSerieId(domain.getChequeraSerieId());
        entity.setProductoId(domain.getProductoId());
        entity.setAlternativaId(domain.getAlternativaId());
        entity.setCuotaId(domain.getCuotaId());
        entity.setPayload(domain.getPayload());
        entity.setCreated(domain.getCreated());
        entity.setUpdated(domain.getUpdated());
        return entity;
    }

}
