package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.entity.ChequeraFacturacionElectronicaEntity;

@Component
public class ChequeraFacturacionElectronicaMapper {

    public DelegacionFacturacionElectronica toDomain(ChequeraFacturacionElectronicaEntity entity) {
        if (entity == null) return null;
        return DelegacionFacturacionElectronica.builder()
                .chequeraFacturacionElectronicaId(entity.getChequeraFacturacionElectronicaId())
                .chequeraId(entity.getChequeraId())
                .cuit(valor(entity.getCuit()))
                .razonSocial(valor(entity.getRazonSocial()))
                .domicilio(valor(entity.getDomicilio()))
                .email(valor(entity.getEmail()))
                .condicionIva(valor(entity.getCondicionIva()))
                .build();
    }

    public ChequeraFacturacionElectronicaEntity toEntity(DelegacionFacturacionElectronica domain) {
        if (domain == null) return null;
        return ChequeraFacturacionElectronicaEntity.builder()
                .chequeraFacturacionElectronicaId(domain.getChequeraFacturacionElectronicaId())
                .chequeraId(domain.getChequeraId())
                .cuit(valor(domain.getCuit()))
                .razonSocial(valor(domain.getRazonSocial()))
                .domicilio(valor(domain.getDomicilio()))
                .email(valor(domain.getEmail()))
                .condicionIva(valor(domain.getCondicionIva()))
                .build();
    }

    private String valor(String value) {
        return value == null ? "" : value;
    }

}
