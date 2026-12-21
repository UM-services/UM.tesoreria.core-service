package um.tesoreria.core.hexagonal.notificacion.domain.ports.out;

import um.tesoreria.core.hexagonal.notificacion.domain.model.ComprobanteNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.CorreoNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.DomicilioNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ProveedorComprobanteNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ProveedorMovimientoNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ProveedorNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ProveedorValorNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ValorMovimientoNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ValorNotificacion;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface NotificacionGateway {

    Optional<DomicilioNotificacion> findDomicilio(BigDecimal personaId, Integer documentoId);

    String findFacultadNombre(Integer facultadId);

    Optional<Long> findPersonaSuspendidoIdByUnique(BigDecimal personaId, Integer documentoId);

    Optional<ProveedorMovimientoNotificacion> findProveedorMovimiento(Long proveedorMovimientoId);

    Optional<ProveedorNotificacion> findProveedor(Integer proveedorId);

    List<ProveedorComprobanteNotificacion> findProveedorComprobantesByOrdenPago(Long ordenPagoId);

    List<ProveedorMovimientoNotificacion> findProveedorMovimientosByIds(List<Long> ids);

    List<ComprobanteNotificacion> findAllComprobantes();

    List<ProveedorValorNotificacion> findProveedorValoresByProveedorMovimientoId(Long proveedorMovimientoId);

    List<ValorMovimientoNotificacion> findValorMovimientosByIds(List<Long> ids);

    List<ValorNotificacion> findAllValores();

    String publicarCorreo(CorreoNotificacion correo);

}
