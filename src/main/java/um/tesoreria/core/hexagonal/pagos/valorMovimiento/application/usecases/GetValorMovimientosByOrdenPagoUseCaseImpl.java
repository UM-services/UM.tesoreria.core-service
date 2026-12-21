package um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientosByOrdenPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out.ProveedorValorIdsPort;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out.ValorMovimientoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetValorMovimientosByOrdenPagoUseCaseImpl implements GetValorMovimientosByOrdenPagoUseCase {

    private final ProveedorValorIdsPort proveedorValorIdsPort;
    private final ValorMovimientoRepository valorMovimientoRepository;

    @Override
    public List<ValorMovimiento> getValorMovimientosByOrdenPago(Long proveedorMovimientoId) {
        List<Long> ids = proveedorValorIdsPort.findValorMovimientoIdsByProveedorMovimientoId(proveedorMovimientoId);
        if (ids.isEmpty()) {
            return List.of();
        }
        return valorMovimientoRepository
                .findAllByValorMovimientoIdInAndEstadoNotAndEstadoNotOrderByFechaContableAscOrdenContableAsc(
                        ids, "Anulado", "Reemplazado");
    }
}
