package um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.Entrega;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.out.EntregaRepository;
import um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.persistence.mapper.EntregaMapper;
import um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.persistence.repository.JpaEntregaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaEntregaRepositoryAdapter implements EntregaRepository {

    private final JpaEntregaRepository jpaRepository;
    private final EntregaMapper mapper;

    @Override
    public Optional<Entrega> findById(Long entregaId) {
        return jpaRepository.findById(entregaId).map(mapper::toDomain);
    }

    @Override
    public Optional<Entrega> findByEntregaId(Long entregaId) {
        return jpaRepository.findByEntregaId(entregaId).map(mapper::toDomain);
    }

    @Override
    public List<Entrega> findAllByEntregaIdIn(List<Long> entregaIds) {
        if (entregaIds == null || entregaIds.isEmpty()) return List.of();
        return jpaRepository.findAllByEntregaIdIn(entregaIds).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Entrega> findAllByEntregaIdInOrderByFechaContableAscOrdenContableAsc(List<Long> entregaIds) {
        if (entregaIds == null || entregaIds.isEmpty()) return List.of();
        return jpaRepository.findAllByEntregaIdInOrderByFechaContableAscOrdenContableAsc(entregaIds).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public List<Entrega> findAllByEntregaIdInAndAnuladaOrderByFechaContableAscOrdenContableAsc(
            List<Long> entregaIds, Byte anulada) {
        if (entregaIds == null || entregaIds.isEmpty()) return List.of();
        return jpaRepository
                .findAllByEntregaIdInAndAnuladaOrderByFechaContableAscOrdenContableAsc(entregaIds, anulada).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public java.util.Optional<Integer> findMaxOrdenContableByFecha(OffsetDateTime fechaContable) {
        return jpaRepository.findFirstByFechaContableOrderByOrdenContableDesc(fechaContable)
                .map(entity -> entity.getOrdenContable());
    }

    @Override
    public Entrega save(Entrega entrega) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(entrega)));
    }

    @Override
    public void deleteByEntregaId(Long entregaId) {
        jpaRepository.deleteByEntregaId(entregaId);
    }
}
