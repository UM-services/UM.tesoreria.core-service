package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetLastProveedorMovimientoByOrdenPagoUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoComprobanteGateway;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetLastProveedorMovimientoByOrdenPagoUseCaseImpl implements GetLastProveedorMovimientoByOrdenPagoUseCase {
    private static final Integer TT_PAGOS = 4;

    private final ProveedorMovimientoRepository repository;
    private final ProveedorMovimientoComprobanteGateway comprobanteGateway;

    @Override
    public Optional<ProveedorMovimiento> getLastProveedorMovimientoByOrdenPago(Integer prefijo) {
        List<Integer> comprobanteIds = comprobanteGateway
                .findComprobanteIdsByOrdenPagoAndTipoTransaccion(TT_PAGOS);
        return repository.findTopByPrefijoAndComprobanteIdInOrderByNumeroComprobanteDesc(prefijo, comprobanteIds);
    }
}
