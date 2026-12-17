package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DetalleFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronicaSolicitud;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.PagoFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.ReciboFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.ChequeraCuotaResumenResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.ComprobanteResumenResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.DelegacionRequest;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.DelegacionResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.DetalleFacturacionElectronicaResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.PagoFacturacionElectronicaResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.ProductoNombreResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.ReciboFacturacionElectronicaResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.TipoPagoNombreResponse;

import java.util.List;

@Component
public class FacturacionElectronicaChequeraDtoMapper {

    public DelegacionFacturacionElectronicaSolicitud toDomain(DelegacionRequest request) {
        if (request == null) {
            return null;
        }
        return DelegacionFacturacionElectronicaSolicitud.builder()
                .cuit(request.getCuit())
                .razonSocial(request.getRazonSocial())
                .domicilio(request.getDomicilio())
                .email(request.getEmail())
                .condicionIva(request.getCondicionIva())
                .build();
    }

    public DelegacionResponse toResponse(DelegacionFacturacionElectronica delegacion) {
        if (delegacion == null) {
            return null;
        }
        return DelegacionResponse.builder()
                .chequeraFacturacionElectronicaId(delegacion.getChequeraFacturacionElectronicaId())
                .chequeraId(delegacion.getChequeraId())
                .cuit(valor(delegacion.getCuit()))
                .razonSocial(valor(delegacion.getRazonSocial()))
                .domicilio(valor(delegacion.getDomicilio()))
                .email(valor(delegacion.getEmail()))
                .condicionIva(valor(delegacion.getCondicionIva()))
                .build();
    }

    public DetalleFacturacionElectronicaResponse toResponse(DetalleFacturacionElectronica detalle) {
        if (detalle == null) {
            return null;
        }
        return DetalleFacturacionElectronicaResponse.builder()
                .delegacion(toResponse(detalle.getDelegacion()))
                .recibos(detalle.getRecibos() == null
                        ? List.of()
                        : detalle.getRecibos().stream().map(this::toResponse).toList())
                .pagos(detalle.getPagos() == null
                        ? List.of()
                        : detalle.getPagos().stream().map(this::toResponse).toList())
                .build();
    }

    public ReciboFacturacionElectronicaResponse toResponse(ReciboFacturacionElectronica recibo) {
        if (recibo == null) {
            return null;
        }
        return ReciboFacturacionElectronicaResponse.builder()
                .facturacionElectronicaId(recibo.getFacturacionElectronicaId())
                .chequeraPagoId(recibo.getChequeraPagoId())
                .comprobanteId(recibo.getComprobanteId())
                .numeroComprobante(recibo.getNumeroComprobante())
                .comprobante(ComprobanteResumenResponse.builder()
                        .descripcion(valor(recibo.getComprobanteDescripcion()))
                        .build())
                .apellido(valor(recibo.getApellido()))
                .nombre(valor(recibo.getNombre()))
                .cuit(valor(recibo.getCuit()))
                .condicionIva(valor(recibo.getCondicionIva()))
                .importe(recibo.getImporte())
                .cae(valor(recibo.getCae()))
                .fechaRecibo(recibo.getFechaRecibo())
                .fechaVencimientoCae(recibo.getFechaVencimientoCae())
                .estadoEnvio(recibo.getEstadoEnvio() == null ? null : recibo.getEstadoEnvio().name())
                .intentosEnvio(recibo.getIntentosEnvio())
                .proximoIntentoEnvio(recibo.getProximoIntentoEnvio())
                .enviadoAt(recibo.getEnviadoAt())
                .errorEnvioCodigo(recibo.getErrorEnvioCodigo())
                .errorEnvioMensaje(recibo.getErrorEnvioMensaje())
                .actualizadoEnvio(recibo.getActualizadoEnvio())
                .build();
    }

    public PagoFacturacionElectronicaResponse toResponse(PagoFacturacionElectronica pago) {
        if (pago == null) {
            return null;
        }
        return PagoFacturacionElectronicaResponse.builder()
                .chequeraPagoId(pago.getChequeraPagoId())
                .alternativaId(pago.getAlternativaId())
                .fecha(pago.getFecha())
                .importe(pago.getImporte())
                .idMercadoPago(pago.getIdMercadoPago())
                .producto(ProductoNombreResponse.builder()
                        .nombre(valor(pago.getProductoNombre()))
                        .build())
                .tipoPago(TipoPagoNombreResponse.builder()
                        .nombre(valor(pago.getTipoPagoNombre()))
                        .build())
                .chequeraCuota(ChequeraCuotaResumenResponse.builder()
                        .mes(pago.getCuotaMes())
                        .anho(pago.getCuotaAnho())
                        .vencimiento1(pago.getCuotaVencimiento1())
                        .importe1(pago.getCuotaImporte1())
                        .build())
                .build();
    }

    private String valor(String value) {
        return value == null ? "" : value;
    }
}
