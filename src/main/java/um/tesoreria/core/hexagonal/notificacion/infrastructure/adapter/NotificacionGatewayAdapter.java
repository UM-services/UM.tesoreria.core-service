package um.tesoreria.core.hexagonal.notificacion.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.PublicarCorreoUseCase;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetProveedorByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorComprobantesByOrdenPagoUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientosByIdsUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetAllComprobantesUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ComprobanteNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.CorreoNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.DomicilioNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ProveedorComprobanteNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ProveedorMovimientoNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ProveedorNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ProveedorValorNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ValorMovimientoNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ValorNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.ports.out.NotificacionGateway;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.FindAllValoresUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientosByIdInUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetDomicilioByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.ports.in.PersonaSuspendidoUseCase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class NotificacionGatewayAdapter implements NotificacionGateway {

    private final GetDomicilioByUniqueUseCase getDomicilioByUniqueUseCase;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final PersonaSuspendidoUseCase personaSuspendidoUseCase;
    private final GetProveedorMovimientoByIdUseCase getProveedorMovimientoByIdUseCase;
    private final GetProveedorByIdUseCase getProveedorByIdUseCase;
    private final GetProveedorComprobantesByOrdenPagoUseCase getProveedorComprobantesByOrdenPagoUseCase;
    private final GetProveedorMovimientosByIdsUseCase getProveedorMovimientosByIdsUseCase;
    private final GetAllComprobantesUseCase getAllComprobantesUseCase;
    private final GetProveedorValoresByProveedorMovimientoIdUseCase getProveedorValoresByProveedorMovimientoIdUseCase;
    private final GetValorMovimientosByIdInUseCase getValorMovimientosByIdInUseCase;
    private final FindAllValoresUseCase findAllValoresUseCase;
    private final PublicarCorreoUseCase publicarCorreoUseCase;

    @Override
    public Optional<DomicilioNotificacion> findDomicilio(BigDecimal personaId, Integer documentoId) {
        return getDomicilioByUniqueUseCase.findOptionalByUnique(personaId, documentoId)
                .map(domicilio -> new DomicilioNotificacion(domicilio.getEmailPersonal(),
                        domicilio.getEmailInstitucional()));
    }

    @Override
    public String findFacultadNombre(Integer facultadId) {
        return getFacultadByIdUseCase.getById(facultadId)
                .map(facultad -> facultad.getNombre())
                .orElseThrow(() -> new IllegalStateException("Cannot find Facultad " + facultadId));
    }

    @Override
    public Optional<Long> findPersonaSuspendidoIdByUnique(BigDecimal personaId, Integer documentoId) {
        try {
            return Optional.of(personaSuspendidoUseCase.findByUnique(personaId, documentoId)
                    .getPersonaSuspendidoId());
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<ProveedorMovimientoNotificacion> findProveedorMovimiento(Long proveedorMovimientoId) {
        return getProveedorMovimientoByIdUseCase.getProveedorMovimientoById(proveedorMovimientoId)
                .map(movimiento -> new ProveedorMovimientoNotificacion(movimiento.getProveedorMovimientoId(),
                        movimiento.getProveedorId(), movimiento.getComprobanteId(), movimiento.getPrefijo(),
                        movimiento.getNumeroComprobante(), movimiento.getFechaComprobante()));
    }

    @Override
    public Optional<ProveedorNotificacion> findProveedor(Integer proveedorId) {
        return getProveedorByIdUseCase.getProveedorById(proveedorId)
                .map(proveedor -> new ProveedorNotificacion(proveedor.getRazonSocial(),
                        proveedor.getEmail(), proveedor.getEmailInterno()));
    }

    @Override
    public List<ProveedorComprobanteNotificacion> findProveedorComprobantesByOrdenPago(Long ordenPagoId) {
        return getProveedorComprobantesByOrdenPagoUseCase.getProveedorComprobantes(ordenPagoId).stream()
                .map(comprobante -> new ProveedorComprobanteNotificacion(
                        comprobante.getProveedorMovimientoIdComprobante(), comprobante.getImporte()))
                .toList();
    }

    @Override
    public List<ProveedorMovimientoNotificacion> findProveedorMovimientosByIds(List<Long> ids) {
        return getProveedorMovimientosByIdsUseCase.getProveedorMovimientosByIds(ids).stream()
                .map(movimiento -> new ProveedorMovimientoNotificacion(movimiento.getProveedorMovimientoId(),
                        movimiento.getProveedorId(), movimiento.getComprobanteId(), movimiento.getPrefijo(),
                        movimiento.getNumeroComprobante(), movimiento.getFechaComprobante()))
                .toList();
    }

    @Override
    public List<ComprobanteNotificacion> findAllComprobantes() {
        return getAllComprobantesUseCase.getAllComprobantes().stream()
                .map(comprobante -> new ComprobanteNotificacion(comprobante.getComprobanteId(),
                        comprobante.getDescripcion()))
                .toList();
    }

    @Override
    public List<ProveedorValorNotificacion> findProveedorValoresByProveedorMovimientoId(Long proveedorMovimientoId) {
        return getProveedorValoresByProveedorMovimientoIdUseCase.getProveedorValores(proveedorMovimientoId).stream()
                .map(proveedorValor -> new ProveedorValorNotificacion(proveedorValor.valorMovimientoId()))
                .toList();
    }

    @Override
    public List<ValorMovimientoNotificacion> findValorMovimientosByIds(List<Long> ids) {
        return getValorMovimientosByIdInUseCase.getValorMovimientos(ids).stream()
                .map(valorMovimiento -> new ValorMovimientoNotificacion(
                        valorMovimiento.valorMovimientoId(), valorMovimiento.valorId(),
                        valorMovimiento.nombreTitular(), valorMovimiento.numero(),
                        valorMovimiento.fechaEmision(), valorMovimiento.importe()))
                .toList();
    }

    @Override
    public List<ValorNotificacion> findAllValores() {
        return findAllValoresUseCase.findAll().stream()
                .map(valor -> new ValorNotificacion(valor.valorId(), valor.concepto()))
                .toList();
    }

    @Override
    public String publicarCorreo(CorreoNotificacion correo) {
        return publicarCorreoUseCase.publicar(correo.getRemitente(), correo.getPara(), correo.getReplyTo(),
                correo.getAsunto(), correo.getCuerpo(), correo.getReferenciaTipo(), correo.getReferenciaId());
    }

}
