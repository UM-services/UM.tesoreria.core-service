package um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.in.GetArticuloByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticulo;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.out.ProveedorArticuloRepository;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.persistence.mapper.ProveedorArticuloMapper;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.persistence.repository.JpaProveedorArticuloRepository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaProveedorArticuloRepositoryAdapter implements ProveedorArticuloRepository {

    private final JpaProveedorArticuloRepository jpaRepository;
    private final ProveedorArticuloMapper mapper;
    private final GetArticuloByIdUseCase getArticuloByIdUseCase;

    @Override
    public List<ProveedorArticulo> findAllByProveedorMovimientoId(Long proveedorMovimientoId) {
        return enrich(jpaRepository.findAllByProveedorMovimientoIdOrderByOrdenAsc(proveedorMovimientoId));
    }

    @Override
    public List<ProveedorArticulo> findAllByProveedorMovimientoIdIn(List<Long> proveedorMovimientoIds) {
        if (proveedorMovimientoIds == null || proveedorMovimientoIds.isEmpty()) return List.of();
        return enrich(jpaRepository
                .findAllByProveedorMovimientoIdInOrderByProveedorMovimientoIdAscOrdenAsc(proveedorMovimientoIds));
    }

    @Override
    public List<ProveedorArticulo> findAllByProveedorMovimientoIdInOrderByOrden(List<Long> proveedorMovimientoIds) {
        if (proveedorMovimientoIds == null || proveedorMovimientoIds.isEmpty()) return List.of();
        return enrich(jpaRepository.findAllByProveedorMovimientoIdInOrderByOrdenAsc(proveedorMovimientoIds));
    }

    @Override
    public List<ProveedorArticulo> findAllByProveedorArticuloIdIn(Collection<Long> proveedorArticuloIds) {
        if (proveedorArticuloIds == null || proveedorArticuloIds.isEmpty()) return List.of();
        return jpaRepository.findAllByProveedorArticuloIdIn(proveedorArticuloIds).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public List<ProveedorArticulo> findAllByProveedorMovimientoIdInAndEntregadoOrderByOrden(
            List<Long> proveedorMovimientoIds, BigDecimal entregado) {
        if (proveedorMovimientoIds == null || proveedorMovimientoIds.isEmpty()) return List.of();
        return enrich(jpaRepository.findAllByProveedorMovimientoIdInAndEntregadoOrderByOrdenAsc(
                proveedorMovimientoIds, entregado));
    }

    @Override
    public List<ProveedorArticulo> findAllByProveedorMovimientoIdOrderByOrden(Long proveedorMovimientoId) {
        return enrich(jpaRepository.findAllByProveedorMovimientoIdOrderByOrdenAsc(proveedorMovimientoId));
    }

    @Override
    public List<ProveedorArticulo> findAllByProveedorMovimientoIdAndEntregadoOrderByOrden(
            Long proveedorMovimientoId, BigDecimal entregado) {
        return enrich(jpaRepository.findAllByProveedorMovimientoIdAndEntregadoOrderByOrdenAsc(
                proveedorMovimientoId, entregado));
    }

    @Override
    public Optional<ProveedorArticulo> findById(Long proveedorArticuloId) {
        return jpaRepository.findById(proveedorArticuloId).map(mapper::toDomain).map(this::enrich);
    }

    @Override
    public ProveedorArticulo save(ProveedorArticulo proveedorArticulo) {
        return enrich(mapper.toDomain(jpaRepository.save(mapper.toEntity(proveedorArticulo))));
    }

    @Override
    public void deleteById(Long proveedorArticuloId) {
        jpaRepository.deleteById(proveedorArticuloId);
    }

    @Override
    public void deleteAllByIdIn(List<Long> proveedorArticuloIds) {
        jpaRepository.deleteAllByProveedorArticuloIdIn(proveedorArticuloIds);
    }

    private List<ProveedorArticulo> enrich(List<um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.persistence.entity.ProveedorArticuloEntity> entities) {
        return entities.stream().map(mapper::toDomain).map(this::enrich).toList();
    }

    private ProveedorArticulo enrich(ProveedorArticulo domain) {
        if (domain == null || domain.getArticuloId() == null) return domain;
        return getArticuloByIdUseCase.getArticuloById(domain.getArticuloId())
                .map(articulo -> domain.withArticulo(articulo.getNombre(), articulo.getDirecto()))
                .orElse(domain);
    }
}
