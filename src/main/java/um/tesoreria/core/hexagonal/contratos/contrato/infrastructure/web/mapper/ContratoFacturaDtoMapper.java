package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoFactura;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoFacturaRequest;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoFacturaResponse;

@Component
public class ContratoFacturaDtoMapper {
    public ContratoFactura toDomain(ContratoFacturaRequest r) {
        if (r == null) return null;
        return ContratoFactura.builder().contratofacturaId(r.getContratofacturaId()).contratoId(r.getContratoId())
                .comprobanteId(r.getComprobanteId()).prefijo(r.getPrefijo() == null ? 0 : r.getPrefijo())
                .numerocomprobante(r.getNumerocomprobante()).fecha(r.getFecha())
                .importe(r.getImporte() == null ? java.math.BigDecimal.ZERO : r.getImporte())
                .pendiente(r.getPendiente() == null ? (byte) 0 : r.getPendiente())
                .excluido(r.getExcluido() == null ? (byte) 0 : r.getExcluido())
                .acreditacion(r.getAcreditacion()).envio(r.getEnvio() == null ? 0 : r.getEnvio())
                .cbu(r.getCbu() == null ? "" : r.getCbu()).build();
    }

    public ContratoFacturaResponse toResponse(ContratoFactura d) {
        if (d == null) return null;
        return ContratoFacturaResponse.builder().contratofacturaId(d.getContratofacturaId())
                .contratoId(d.getContratoId()).comprobanteId(d.getComprobanteId()).prefijo(d.getPrefijo())
                .numerocomprobante(d.getNumerocomprobante()).fecha(d.getFecha()).importe(d.getImporte())
                .pendiente(d.getPendiente()).excluido(d.getExcluido()).acreditacion(d.getAcreditacion())
                .envio(d.getEnvio()).cbu(d.getCbu()).created(d.getCreated()).updated(d.getUpdated()).build();
    }
}
