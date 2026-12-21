package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.notificacion.domain.ports.in.NotificacionUseCase;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.NotificacionOrdenPagoPort;

@Component
@RequiredArgsConstructor
public class NotificacionOrdenPagoAdapter implements NotificacionOrdenPagoPort {

    private final NotificacionUseCase notificacionUseCase;

    @Override
    public void notificar(Long proveedorMovimientoId) {
        notificacionUseCase.notifyPagoProveedor(proveedorMovimientoId);
    }

}
