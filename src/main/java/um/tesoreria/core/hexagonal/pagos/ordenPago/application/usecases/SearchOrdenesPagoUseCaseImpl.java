package um.tesoreria.core.hexagonal.pagos.ordenPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoValidacionException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoFiltro;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResumen;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.in.SearchOrdenesPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoConsultaRepository;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoSedePort;

import java.util.List;

/**
 * Listado de órdenes de pago del legacy `frmListadoOrdenesPago`: comprobante 6 dentro del
 * ejercicio, sólo con valores, vigentes y anuladas, acotado a la sede del usuario.
 */
@Component
@RequiredArgsConstructor
public class SearchOrdenesPagoUseCaseImpl implements SearchOrdenesPagoUseCase {

    private final OrdenPagoConsultaRepository repository;
    private final OrdenPagoSedePort sedePort;

    @Override
    @Transactional(readOnly = true)
    public List<OrdenPagoResumen> search(OrdenPagoFiltro filtro, Long userId) {
        if (filtro == null || filtro.ejercicioId() == null) {
            throw new OrdenPagoValidacionException(List.of("El ejercicio es obligatorio"));
        }
        if (filtro.desde() != null && filtro.hasta() != null && filtro.desde().isAfter(filtro.hasta())) {
            throw new OrdenPagoValidacionException(List.of("La fecha desde no puede ser posterior a la fecha hasta"));
        }
        return repository.search(filtro.conGeografica(sedePort.resolverGeografica(userId)));
    }
}
