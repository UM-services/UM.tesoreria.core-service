package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoOrdenPago;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.SearchProveedorMovimientosOrdenPagoUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SearchProveedorMovimientosOrdenPagoUseCaseImpl
        implements SearchProveedorMovimientosOrdenPagoUseCase {

    private final ProveedorMovimientoRepository repository;

    @Override
    public List<ProveedorMovimientoOrdenPago> search(Request request) {
        if (request == null) {
            return List.of();
        }
        return repository.findOrdenesPago(
                request.fechaDesde(),
                request.fechaHasta(),
                request.desde(),
                request.hastaExclusivo(),
                request.geograficaId(),
                request.proveedorId());
    }
}
