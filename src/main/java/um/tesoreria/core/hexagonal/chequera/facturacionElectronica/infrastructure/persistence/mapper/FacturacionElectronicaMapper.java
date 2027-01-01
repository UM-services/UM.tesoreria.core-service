package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.FacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.entity.FacturacionElectronicaEntity;

@Component
public class FacturacionElectronicaMapper {

    public FacturacionElectronica toDomain(FacturacionElectronicaEntity entity) {
        if (entity == null) {
            return null;
        }
        return FacturacionElectronica.builder()
                .facturacionElectronicaId(entity.getFacturacionElectronicaId())
                .chequeraPagoId(entity.getChequeraPagoId())
                .comprobanteId(entity.getComprobanteId())
                .numeroComprobante(entity.getNumeroComprobante())
                .personaId(entity.getPersonaId())
                .tipoDocumento(entity.getTipoDocumento())
                .apellido(entity.getApellido())
                .nombre(entity.getNombre())
                .cuit(entity.getCuit())
                .condicionIva(entity.getCondicionIva())
                .importe(entity.getImporte())
                .cae(entity.getCae())
                .fechaRecibo(entity.getFechaRecibo())
                .fechaVencimientoCae(entity.getFechaVencimientoCae())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public FacturacionElectronicaEntity toEntity(FacturacionElectronica domain) {
        if (domain == null) {
            return null;
        }
        return FacturacionElectronicaEntity.builder()
                .facturacionElectronicaId(domain.getFacturacionElectronicaId())
                .chequeraPagoId(domain.getChequeraPagoId())
                .comprobanteId(domain.getComprobanteId())
                .numeroComprobante(domain.getNumeroComprobante())
                .personaId(domain.getPersonaId())
                .tipoDocumento(domain.getTipoDocumento())
                .apellido(domain.getApellido())
                .nombre(domain.getNombre())
                .cuit(domain.getCuit())
                .condicionIva(domain.getCondicionIva())
                .importe(domain.getImporte())
                .cae(domain.getCae())
                .fechaRecibo(domain.getFechaRecibo())
                .fechaVencimientoCae(domain.getFechaVencimientoCae())
                .build();
    }

    public void copyBusinessFields(FacturacionElectronicaEntity target, FacturacionElectronica source) {
        target.setChequeraPagoId(source.getChequeraPagoId());
        target.setComprobanteId(source.getComprobanteId());
        target.setNumeroComprobante(source.getNumeroComprobante());
        target.setPersonaId(source.getPersonaId());
        target.setTipoDocumento(source.getTipoDocumento());
        target.setApellido(source.getApellido());
        target.setNombre(source.getNombre());
        target.setCuit(source.getCuit());
        target.setCondicionIva(source.getCondicionIva());
        target.setImporte(source.getImporte());
        target.setCae(source.getCae());
        target.setFechaRecibo(source.getFechaRecibo());
        target.setFechaVencimientoCae(source.getFechaVencimientoCae());
    }
}
