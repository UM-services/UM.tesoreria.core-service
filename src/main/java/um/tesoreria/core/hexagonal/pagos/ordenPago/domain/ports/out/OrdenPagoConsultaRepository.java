package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out;

import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDatos;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoFiltro;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResumen;

import java.util.List;
import java.util.Optional;

public interface OrdenPagoConsultaRepository {

    List<OrdenPagoResumen> search(OrdenPagoFiltro filtro);

    Optional<OrdenPagoResumen> findOrdenPago(Long proveedorMovimientoId);

    OrdenPagoResumen updateDatos(Long proveedorMovimientoId, OrdenPagoDatos datos);
}
