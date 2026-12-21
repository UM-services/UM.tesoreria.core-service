package um.tesoreria.core.hexagonal.pagos.proveedorPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByFacturasUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.out.ProveedorPagoRepository;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetProveedorPagosByFacturasUseCaseImpl implements GetProveedorPagosByFacturasUseCase {

    private final ProveedorPagoRepository repository;

    @Override
    public List<ProveedorPago> getProveedorPagosByFacturas(Collection<Long> facturaIds, OffsetDateTime fechaHasta) {
        if (facturaIds == null || facturaIds.isEmpty()) {
            return List.of();
        }
        return repository.findAllByProveedorMovimientoIdFacturaInAndFechaPagoLessThanEqual(facturaIds, fechaHasta);
    }

}
