package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDatos;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResumen;

public interface UpdateOrdenPagoDatosUseCase {

    OrdenPagoResumen updateDatos(Long proveedorMovimientoId, OrdenPagoDatos datos, Long userId);
}
