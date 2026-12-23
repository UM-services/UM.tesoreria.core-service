package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDatos;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoFiltro;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResumen;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.dto.OrdenPagoDatosRequest;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.dto.OrdenPagoResumenResponse;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.dto.OrdenPagoSearchRequest;

@Component
public class OrdenPagoConsultaDtoMapper {

    public OrdenPagoFiltro toDomain(OrdenPagoSearchRequest request) {
        if (request == null) {
            return null;
        }
        return new OrdenPagoFiltro(request.ejercicioId(), request.proveedorId(), request.desde(), request.hasta(),
                request.numeroValor(), request.texto(), null);
    }

    public OrdenPagoDatos toDomain(OrdenPagoDatosRequest request) {
        return request == null ? null : new OrdenPagoDatos(request.nombreBeneficiario(), request.concepto());
    }

    public OrdenPagoResumenResponse toResponse(OrdenPagoResumen resumen) {
        return new OrdenPagoResumenResponse(
                resumen.proveedorMovimientoId(),
                resumen.prefijo(),
                resumen.numeroComprobante(),
                resumen.proveedorId(),
                resumen.proveedor(),
                resumen.nombreBeneficiario(),
                resumen.concepto(),
                resumen.fechaComprobante(),
                resumen.importe(),
                resumen.fechaAnulacion(),
                resumen.anulada(),
                resumen.geograficaId());
    }
}
