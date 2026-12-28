package um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.compra.domain.model.OrdenPagoEliminable;
import um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.dto.OrdenPagoEliminableResponse;

@Component
public class OrdenPagoEliminableDtoMapper {

    public OrdenPagoEliminableResponse toResponse(OrdenPagoEliminable orden) {
        return new OrdenPagoEliminableResponse(orden.proveedorMovimientoId(), orden.prefijo(),
                orden.numeroComprobante(), orden.fechaComprobante(), orden.nombreBeneficiario(), orden.concepto(),
                orden.importe(), orden.fechaAnulacion(), orden.motivo(), orden.geograficaId(),
                orden.ejercicioBloqueado());
    }
}
