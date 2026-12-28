package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoByOrdenPagoUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoComprobanteGateway;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetProveedorMovimientoByOrdenPagoUseCaseImpl implements GetProveedorMovimientoByOrdenPagoUseCase {
    private final ProveedorMovimientoRepository repository;
    private final ProveedorMovimientoComprobanteGateway comprobanteGateway;

    @Override
    public Optional<ProveedorMovimiento> getProveedorMovimientoByOrdenPago(Integer prefijo, Long numeroComprobante) {
        List<Integer> comprobanteIds = comprobanteGateway.findComprobanteIdsByOrdenPago();
        return repository.findByPrefijoAndNumeroComprobanteAndComprobanteIdIn(prefijo, numeroComprobante, comprobanteIds);
    }
}
