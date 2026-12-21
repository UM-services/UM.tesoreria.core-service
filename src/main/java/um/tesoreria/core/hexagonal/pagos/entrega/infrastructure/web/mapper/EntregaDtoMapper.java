package um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.Entrega;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaDetalle;
import um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.web.dto.EntregaDetalleResponse;
import um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.web.dto.EntregaResponse;

@Component
public class EntregaDtoMapper {

    public EntregaResponse toResponse(Entrega domain) {
        if (domain == null) return null;
        return EntregaResponse.builder()
                .entregaId(domain.entregaId())
                .fecha(domain.fecha())
                .ubicacionId(domain.ubicacionId())
                .recibe(domain.recibe())
                .observacion(domain.observacion())
                .fechaContable(domain.fechaContable())
                .ordenContable(domain.ordenContable())
                .anulada(domain.anulada())
                .tipo(domain.tipo())
                .trackId(domain.trackId())
                .build();
    }

    public EntregaDetalleResponse toResponse(EntregaDetalle domain) {
        if (domain == null) return null;
        return EntregaDetalleResponse.builder()
                .entregaDetalleId(domain.entregaDetalleId())
                .entregaId(domain.entregaId())
                .articuloId(domain.articuloId())
                .proveedorMovimientoId(domain.proveedorMovimientoId())
                .orden(domain.orden())
                .concepto(domain.concepto())
                .cantidad(domain.cantidad())
                .trackId(domain.trackId())
                .proveedorArticuloId(domain.proveedorArticuloId())
                .build();
    }
}
