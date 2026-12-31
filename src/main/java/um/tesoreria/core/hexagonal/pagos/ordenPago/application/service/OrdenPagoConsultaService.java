package um.tesoreria.core.hexagonal.pagos.ordenPago.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDatos;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoFiltro;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResumen;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.in.SearchOrdenesPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.in.UpdateOrdenPagoDatosUseCase;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrdenPagoConsultaService {

    private final SearchOrdenesPagoUseCase searchOrdenesPagoUseCase;
    private final UpdateOrdenPagoDatosUseCase updateOrdenPagoDatosUseCase;

    public List<OrdenPagoResumen> search(OrdenPagoFiltro filtro, Long userId) {
        return searchOrdenesPagoUseCase.search(filtro, userId);
    }

    public OrdenPagoResumen updateDatos(Long proveedorMovimientoId, OrdenPagoDatos datos, Long userId) {
        return updateOrdenPagoDatosUseCase.updateDatos(proveedorMovimientoId, datos, userId);
    }
}
