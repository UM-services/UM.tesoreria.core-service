package um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaAjusteCosto;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaDetalle;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.out.EntregaDetalleRepository;
import um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.persistence.mapper.EntregaDetalleMapper;
import um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.persistence.repository.JpaEntregaDetalleRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaEntregaDetalleRepositoryAdapter implements EntregaDetalleRepository {

    private final JpaEntregaDetalleRepository jpaRepository;
    private final EntregaDetalleMapper mapper;

    @Override
    public List<EntregaDetalle> findAllByProveedorMovimientoIdIn(List<Long> proveedorMovimientoIds) {
        if (proveedorMovimientoIds == null || proveedorMovimientoIds.isEmpty()) return List.of();
        return jpaRepository
                .findAllByProveedorMovimientoIdInOrderByProveedorMovimientoIdAscOrdenAsc(proveedorMovimientoIds)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<EntregaDetalle> findAllByProveedorMovimientoIdOrderByOrden(Long proveedorMovimientoId) {
        return jpaRepository.findAllByProveedorMovimientoIdOrderByOrden(proveedorMovimientoId).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public List<EntregaDetalle> findAllByProveedorMovimientoIdInOrderByOrden(List<Long> proveedorMovimientoIds) {
        if (proveedorMovimientoIds == null || proveedorMovimientoIds.isEmpty()) return List.of();
        return jpaRepository.findAllByProveedorMovimientoIdInOrderByOrden(proveedorMovimientoIds).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public List<EntregaDetalle> findAllByEntregaIdOrderByOrden(Long entregaId) {
        return jpaRepository.findAllByEntregaIdOrderByOrden(entregaId).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public List<EntregaDetalle> findAllByProveedorMovimientoIdAndOrden(Long proveedorMovimientoId, Integer orden) {
        return jpaRepository.findAllByProveedorMovimientoIdAndOrden(proveedorMovimientoId, orden).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public List<EntregaDetalle> findAllByProveedorArticuloId(Long proveedorArticuloId) {
        return jpaRepository.findAllByProveedorArticuloId(proveedorArticuloId).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public List<EntregaAjusteCosto> findAjusteCostoByFechaContableGreaterThanEqual(OffsetDateTime fechaContableDesde) {
        return jpaRepository.findAjusteCostoByFechaContableGreaterThanEqual(fechaContableDesde);
    }

    @Override
    public Optional<EntregaDetalle> findById(Long entregaDetalleId) {
        return jpaRepository.findById(entregaDetalleId).map(mapper::toDomain);
    }

    @Override
    public EntregaDetalle save(EntregaDetalle entregaDetalle) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(entregaDetalle)));
    }

    @Override
    public void deleteByEntregaDetalleId(Long entregaDetalleId) {
        jpaRepository.deleteByEntregaDetalleId(entregaDetalleId);
    }
}
