package um.tesoreria.core.hexagonal.pagos.entrega.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.pagos.entrega.application.exception.EntregaDetalleException;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaDetalle;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregaDetallesByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.out.EntregaDetalleRepository;

import java.util.List;

@Service("pagosEntregaDetalleService")
@RequiredArgsConstructor
public class EntregaDetalleService {

    private final EntregaDetalleRepository repository;
    private final GetEntregaDetallesByProveedorMovimientoIdUseCase getEntregaDetalles;

    public List<EntregaDetalle> findAllByProveedorMovimientoId(Long proveedorMovimientoId) {
        return getEntregaDetalles.getEntregaDetallesByProveedorMovimientoId(proveedorMovimientoId);
    }

    public List<EntregaDetalle> findAllByProveedorMovimientoIds(List<Long> proveedorMovimientoIds) {
        return getEntregaDetalles.getEntregaDetallesByProveedorMovimientoIds(proveedorMovimientoIds);
    }

    public List<EntregaDetalle> findAllByEntregaId(Long entregaId) {
        return getEntregaDetalles.getEntregaDetallesByEntregaId(entregaId);
    }

    public List<EntregaDetalle> findAllByProveedorMovimientoIdAndOrden(Long proveedorMovimientoId, Integer orden) {
        return getEntregaDetalles.getEntregaDetallesByProveedorMovimientoIdAndOrden(proveedorMovimientoId, orden);
    }

    public List<EntregaDetalle> findAllByProveedorArticuloId(Long proveedorArticuloId) {
        return getEntregaDetalles.getEntregaDetallesByProveedorArticuloId(proveedorArticuloId);
    }

    public EntregaDetalle findByEntregaDetalleId(Long entregaDetalleId) {
        return getEntregaDetalles.getEntregaDetalleById(entregaDetalleId)
                .orElseThrow(() -> new EntregaDetalleException(entregaDetalleId, "entregaDetalleId"));
    }

    public EntregaDetalle add(EntregaDetalle entregaDetalle) {
        return repository.save(entregaDetalle);
    }

    public void deleteByEntregaDetalleId(Long entregaDetalleId) {
        repository.deleteByEntregaDetalleId(entregaDetalleId);
    }
}
