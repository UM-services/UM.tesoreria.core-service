package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.FacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.FacturacionElectronicaRequest;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.FacturacionElectronicaResponse;

@Component
public class FacturacionElectronicaDtoMapper {

    public FacturacionElectronica toDomain(FacturacionElectronicaRequest request) {
        if (request == null) {
            return null;
        }
        return FacturacionElectronica.builder()
                .facturacionElectronicaId(request.getFacturacionElectronicaId())
                .chequeraPagoId(request.getChequeraPagoId())
                .comprobanteId(request.getComprobanteId())
                .numeroComprobante(request.getNumeroComprobante())
                .personaId(request.getPersonaId())
                .tipoDocumento(request.getTipoDocumento())
                .apellido(request.getApellido())
                .nombre(request.getNombre())
                .cuit(request.getCuit())
                .condicionIva(request.getCondicionIva())
                .importe(request.getImporte())
                .cae(request.getCae())
                .fechaRecibo(request.getFechaRecibo())
                .fechaVencimientoCae(request.getFechaVencimientoCae())
                .build();
    }

    public FacturacionElectronicaResponse toResponse(FacturacionElectronica facturacion,
                                                     Object chequeraPago, Object comprobante) {
        if (facturacion == null) {
            return null;
        }
        return FacturacionElectronicaResponse.builder()
                .facturacionElectronicaId(facturacion.getFacturacionElectronicaId())
                .chequeraPagoId(facturacion.getChequeraPagoId())
                .comprobanteId(facturacion.getComprobanteId())
                .numeroComprobante(facturacion.getNumeroComprobante())
                .personaId(facturacion.getPersonaId())
                .tipoDocumento(facturacion.getTipoDocumento())
                .apellido(facturacion.getApellido())
                .nombre(facturacion.getNombre())
                .cuit(facturacion.getCuit())
                .condicionIva(facturacion.getCondicionIva())
                .importe(facturacion.getImporte())
                .cae(facturacion.getCae())
                .fechaRecibo(facturacion.getFechaRecibo())
                .fechaVencimientoCae(facturacion.getFechaVencimientoCae())
                .chequeraPago(chequeraPago)
                .comprobante(comprobante)
                .created(facturacion.getCreated())
                .updated(facturacion.getUpdated())
                .build();
    }
}
