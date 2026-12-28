package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetAllComprobantesByOrdenPagoAndTipoTransaccionIdUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetAllComprobantesByOrdenPagoUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetAllComprobantesByTipoTransaccionIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoComprobanteGateway;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProveedorMovimientoComprobanteGatewayAdapter implements ProveedorMovimientoComprobanteGateway {

    private final GetAllComprobantesByOrdenPagoAndTipoTransaccionIdUseCase getAllComprobantesByOrdenPagoAndTipoTransaccionIdUseCase;
    private final GetAllComprobantesByOrdenPagoUseCase getAllComprobantesByOrdenPagoUseCase;
    private final GetAllComprobantesByTipoTransaccionIdUseCase getAllComprobantesByTipoTransaccionIdUseCase;

    @Override
    public List<Integer> findComprobanteIdsByOrdenPagoAndTipoTransaccion(Integer tipoTransaccionId) {
        return getAllComprobantesByOrdenPagoAndTipoTransaccionIdUseCase
                .getAllComprobantesByOrdenPagoAndTipoTransaccionId(tipoTransaccionId).stream()
                .map(comprobante -> comprobante.getComprobanteId())
                .toList();
    }

    @Override
    public List<Integer> findComprobanteIdsByOrdenPago() {
        return getAllComprobantesByOrdenPagoUseCase.getAllComprobantesByOrdenPago().stream()
                .map(comprobante -> comprobante.getComprobanteId())
                .toList();
    }

    @Override
    public List<Integer> findComprobanteIdsByTipoTransaccion(Integer tipoTransaccionId) {
        return getAllComprobantesByTipoTransaccionIdUseCase
                .getAllComprobantesByTipoTransaccionId(tipoTransaccionId).stream()
                .map(comprobante -> comprobante.getComprobanteId())
                .toList();
    }

}
