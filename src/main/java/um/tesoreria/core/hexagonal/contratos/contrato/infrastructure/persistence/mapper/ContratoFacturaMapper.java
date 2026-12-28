package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoFactura;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.entity.ContratoFacturaEntity;

@Component
public class ContratoFacturaMapper {
    public ContratoFactura toDomain(ContratoFacturaEntity e) {
        if (e == null) return null;
        return ContratoFactura.builder()
                .contratofacturaId(e.getContratofacturaId()).contratoId(e.getContratoId())
                .comprobanteId(e.getComprobanteId()).prefijo(e.getPrefijo())
                .numerocomprobante(e.getNumerocomprobante()).fecha(e.getFecha())
                .importe(e.getImporte()).pendiente(e.getPendiente()).excluido(e.getExcluido())
                .acreditacion(e.getAcreditacion()).envio(e.getEnvio()).cbu(e.getCbu())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }

    public ContratoFacturaEntity toEntity(ContratoFactura d) {
        if (d == null) return null;
        return ContratoFacturaEntity.builder()
                .contratofacturaId(d.getContratofacturaId()).contratoId(d.getContratoId())
                .comprobanteId(d.getComprobanteId()).prefijo(d.getPrefijo())
                .numerocomprobante(d.getNumerocomprobante()).fecha(d.getFecha())
                .importe(d.getImporte()).pendiente(d.getPendiente()).excluido(d.getExcluido())
                .acreditacion(d.getAcreditacion()).envio(d.getEnvio()).cbu(d.getCbu()).build();
    }
}
