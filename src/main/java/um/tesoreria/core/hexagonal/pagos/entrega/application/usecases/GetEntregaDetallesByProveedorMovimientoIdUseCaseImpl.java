package um.tesoreria.core.hexagonal.pagos.entrega.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaDetalle;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregaDetallesByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.out.EntregaDetalleRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetEntregaDetallesByProveedorMovimientoIdUseCaseImpl
        implements GetEntregaDetallesByProveedorMovimientoIdUseCase {

    private final EntregaDetalleRepository entregaDetalleRepository;

    @Override
    public List<EntregaDetalle> getEntregaDetallesByProveedorMovimientoId(Long proveedorMovimientoId) {
        return entregaDetalleRepository.findAllByProveedorMovimientoIdOrderByOrden(proveedorMovimientoId);
    }

    @Override
    public List<EntregaDetalle> getEntregaDetallesByProveedorMovimientoIds(List<Long> proveedorMovimientoIds) {
        if (proveedorMovimientoIds == null || proveedorMovimientoIds.isEmpty()) {
            return List.of();
        }
        return entregaDetalleRepository.findAllByProveedorMovimientoIdInOrderByOrden(proveedorMovimientoIds);
    }

    @Override
    public List<EntregaDetalle> getEntregaDetallesByEntregaId(Long entregaId) {
        return entregaDetalleRepository.findAllByEntregaIdOrderByOrden(entregaId);
    }

    @Override
    public List<EntregaDetalle> getEntregaDetallesByProveedorMovimientoIdAndOrden(Long proveedorMovimientoId,
                                                                                   Integer orden) {
        return entregaDetalleRepository.findAllByProveedorMovimientoIdAndOrden(proveedorMovimientoId, orden);
    }

    @Override
    public List<EntregaDetalle> getEntregaDetallesByProveedorArticuloId(Long proveedorArticuloId) {
        return entregaDetalleRepository.findAllByProveedorArticuloId(proveedorArticuloId);
    }

    @Override
    public Optional<EntregaDetalle> getEntregaDetalleById(Long entregaDetalleId) {
        return entregaDetalleRepository.findById(entregaDetalleId);
    }
}
