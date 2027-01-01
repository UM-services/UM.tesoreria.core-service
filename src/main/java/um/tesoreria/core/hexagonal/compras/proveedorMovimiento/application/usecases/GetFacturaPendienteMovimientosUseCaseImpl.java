package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.FacturaPendienteMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetFacturaPendienteMovimientosUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetFacturaPendienteMovimientosUseCaseImpl implements GetFacturaPendienteMovimientosUseCase {

    private final ProveedorMovimientoRepository repository;

    @Override
    public List<FacturaPendienteMovimiento> getFacturaPendienteMovimientos(OffsetDateTime fechaDesde,
                                                                           OffsetDateTime fechaHasta) {
        return repository.findForFacturaPendiente(fechaDesde, fechaHasta);
    }

}
