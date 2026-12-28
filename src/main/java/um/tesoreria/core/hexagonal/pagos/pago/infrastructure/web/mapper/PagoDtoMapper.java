package um.tesoreria.core.hexagonal.pagos.pago.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.pago.domain.model.ItemAsiento;
import um.tesoreria.core.hexagonal.pagos.pago.domain.model.Pago;
import um.tesoreria.core.hexagonal.pagos.pago.domain.model.PagoMercadoPago;
import um.tesoreria.core.hexagonal.pagos.pago.infrastructure.web.dto.ItemAsientoResponse;
import um.tesoreria.core.hexagonal.pagos.pago.infrastructure.web.dto.PagoMercadoPagoResponse;
import um.tesoreria.core.hexagonal.pagos.pago.infrastructure.web.dto.PagoResponse;

@Component
public class PagoDtoMapper {

    public PagoResponse toResponse(Pago pago) {
        if (pago == null) {
            return null;
        }
        return PagoResponse.builder()
                .facultadId(pago.getFacultadId())
                .tipoChequeraId(pago.getTipoChequeraId())
                .chequeraSerieId(pago.getChequeraSerieId())
                .productoId(pago.getProductoId())
                .alternativaId(pago.getAlternativaId())
                .cuotaId(pago.getCuotaId())
                .orden(pago.getOrden())
                .fecha(pago.getFecha())
                .importePagado(pago.getImportePagado())
                .reemplazo(pago.getReemplazo())
                .chequeraPagoId(pago.getChequeraPagoId())
                .chequeraPagoReemplazoId(pago.getChequeraPagoReemplazoId())
                .tipoPagoId(pago.getTipoPagoId())
                .build();
    }

    public ItemAsientoResponse toResponse(ItemAsiento item) {
        if (item == null) {
            return null;
        }
        return ItemAsientoResponse.builder()
                .fecha(item.getFecha())
                .numeroCuenta(item.getNumeroCuenta())
                .debita(item.getDebita())
                .importe(item.getImporte())
                .build();
    }

    public PagoMercadoPagoResponse toResponse(PagoMercadoPago pago) {
        if (pago == null) {
            return null;
        }
        return PagoMercadoPagoResponse.builder()
                .chequeraPagoId(pago.getChequeraPagoId())
                .chequeraCuotaId(pago.getChequeraCuotaId())
                .facultadId(pago.getFacultadId())
                .tipoChequeraId(pago.getTipoChequeraId())
                .chequeraSerieId(pago.getChequeraSerieId())
                .productoId(pago.getProductoId())
                .alternativaId(pago.getAlternativaId())
                .cuotaId(pago.getCuotaId())
                .orden(pago.getOrden())
                .mes(pago.getMes())
                .anho(pago.getAnho())
                .fecha(pago.getFecha())
                .acreditacion(pago.getAcreditacion())
                .importe(pago.getImporte())
                .path(pago.getPath())
                .archivo(pago.getArchivo())
                .observaciones(pago.getObservaciones())
                .archivoBancoId(pago.getArchivoBancoId())
                .archivoBancoIdAcreditacion(pago.getArchivoBancoIdAcreditacion())
                .verificador(pago.getVerificador())
                .tipoPagoId(pago.getTipoPagoId())
                .idMercadoPago(pago.getIdMercadoPago())
                .build();
    }
}
