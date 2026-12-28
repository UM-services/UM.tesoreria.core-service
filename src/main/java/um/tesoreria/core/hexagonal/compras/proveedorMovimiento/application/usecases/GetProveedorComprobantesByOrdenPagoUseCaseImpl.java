package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorComprobante;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorComprobantesByOrdenPagoUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorComprobanteRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetProveedorComprobantesByOrdenPagoUseCaseImpl
        implements GetProveedorComprobantesByOrdenPagoUseCase {

    private final ProveedorComprobanteRepository repository;

    @Override
    public List<ProveedorComprobante> getProveedorComprobantes(Long proveedorMovimientoId) {
        return repository.findAllByProveedorMovimientoIdOrdenPago(proveedorMovimientoId);
    }
}
