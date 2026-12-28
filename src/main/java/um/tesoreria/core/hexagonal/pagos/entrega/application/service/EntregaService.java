package um.tesoreria.core.hexagonal.pagos.entrega.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.pagos.entrega.application.exception.EntregaException;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.Entrega;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaAsignacion;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaDetalle;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregaAsignacionesByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregaDetallesByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.UpdateEntregaAsientoUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.out.EntregaRepository;

import java.util.List;

@Service("pagosEntregaService")
@RequiredArgsConstructor
public class EntregaService {

    private static final byte NO_ANULADA = 0;

    private final EntregaRepository entregaRepository;
    private final GetEntregaAsignacionesByProveedorMovimientoIdUseCase getEntregaAsignaciones;
    private final GetEntregaDetallesByProveedorMovimientoIdUseCase getEntregaDetalles;
    private final UpdateEntregaAsientoUseCase updateEntregaAsiento;

    public Entrega findById(Long entregaId) {
        return entregaRepository.findById(entregaId)
                .orElseThrow(() -> new EntregaException(entregaId));
    }

    public Entrega findByEntregaId(Long entregaId) {
        return findById(entregaId);
    }

    public List<EntregaAsignacion> findAsignacionesByProveedorMovimientoId(List<Long> proveedorMovimientoIds) {
        return getEntregaAsignaciones.getEntregaAsignaciones(proveedorMovimientoIds);
    }

    public Entrega updateAsiento(Entrega entrega) {
        return updateEntregaAsiento.updateAsiento(entrega);
    }

    public List<Entrega> findAllDetalleByProveedorMovimientoId(Long proveedorMovimientoId, Boolean soloActivas) {
        List<Long> entregaIds = getEntregaDetalles.getEntregaDetallesByProveedorMovimientoId(proveedorMovimientoId)
                .stream()
                .map(EntregaDetalle::entregaId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        return findEntregas(entregaIds, soloActivas);
    }

    public List<Entrega> findAllDetalleByProveedorMovimientoIds(List<Long> proveedorMovimientoIds,
                                                                Boolean soloActivas) {
        List<Long> entregaIds = getEntregaDetalles.getEntregaDetallesByProveedorMovimientoIds(proveedorMovimientoIds)
                .stream()
                .map(EntregaDetalle::entregaId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        return findEntregas(entregaIds, soloActivas);
    }

    private List<Entrega> findEntregas(List<Long> entregaIds, Boolean soloActivas) {
        if (entregaIds.isEmpty()) {
            return List.of();
        }
        if (Boolean.TRUE.equals(soloActivas)) {
            return entregaRepository.findAllByEntregaIdInAndAnuladaOrderByFechaContableAscOrdenContableAsc(
                    entregaIds, NO_ANULADA);
        }
        return entregaRepository.findAllByEntregaIdInOrderByFechaContableAscOrdenContableAsc(entregaIds);
    }

    public Entrega add(Entrega entrega) {
        return entregaRepository.save(entrega);
    }

    public Entrega update(Entrega newEntrega, Long entregaId) {
        Entrega actual = findById(entregaId);
        Entrega actualizada = new Entrega(
                entregaId,
                newEntrega.fecha(),
                newEntrega.ubicacionId(),
                newEntrega.recibe() != null ? newEntrega.recibe() : actual.recibe(),
                newEntrega.observacion() != null ? newEntrega.observacion() : actual.observacion(),
                newEntrega.fechaContable(),
                newEntrega.ordenContable(),
                newEntrega.anulada() != null ? newEntrega.anulada() : actual.anulada(),
                newEntrega.tipo() != null ? newEntrega.tipo() : actual.tipo(),
                newEntrega.trackId() != null ? newEntrega.trackId() : actual.trackId());
        return entregaRepository.save(actualizada);
    }

    public void deleteByEntregaId(Long entregaId) {
        entregaRepository.deleteByEntregaId(entregaId);
    }
}
