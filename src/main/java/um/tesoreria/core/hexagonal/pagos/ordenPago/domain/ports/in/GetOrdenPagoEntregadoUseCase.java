package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoEntregado;

public interface GetOrdenPagoEntregadoUseCase {
    OrdenPagoEntregado findByOrdenPagoId(Long ordenPagoId);
}
