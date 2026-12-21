package um.tesoreria.core.hexagonal.notificacion.domain.ports.in;

import um.tesoreria.core.hexagonal.notificacion.domain.model.PersonaSuspendidoNotificacion;

public interface NotificacionUseCase {

    String notifyDeudorSuspendido(PersonaSuspendidoNotificacion personaSuspendido);

    String notifyPagoProveedor(Long proveedorMovimientoId);

}
