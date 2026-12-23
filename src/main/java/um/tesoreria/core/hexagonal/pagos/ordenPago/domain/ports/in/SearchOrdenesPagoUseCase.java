package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoFiltro;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResumen;

import java.util.List;

public interface SearchOrdenesPagoUseCase {

    List<OrdenPagoResumen> search(OrdenPagoFiltro filtro, Long userId);
}
