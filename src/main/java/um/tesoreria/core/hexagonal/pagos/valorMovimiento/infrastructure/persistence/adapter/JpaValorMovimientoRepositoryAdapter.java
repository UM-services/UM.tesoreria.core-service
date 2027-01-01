package um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out.ValorMovimientoRepository;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.persistence.mapper.ValorMovimientoMapper;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.persistence.repository.JpaValorMovimientoRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaValorMovimientoRepositoryAdapter implements ValorMovimientoRepository {

    private final JpaValorMovimientoRepository jpaRepository;
    private final ValorMovimientoMapper mapper;

    @Override
    public Optional<ValorMovimiento> findById(Long valorMovimientoId) {
        return jpaRepository.findById(valorMovimientoId).map(mapper::toDomain);
    }

    @Override
    public List<ValorMovimiento> findAllByIdIn(List<Long> valorMovimientoIds) {
        if (valorMovimientoIds == null || valorMovimientoIds.isEmpty()) {
            return List.of();
        }
        return jpaRepository.findAllByValorMovimientoIdInOrderByValorMovimientoIdAsc(valorMovimientoIds).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Long> findIds(List<Long> valorMovimientoIds, Long numero, String nombreTitular) {
        return jpaRepository.findIds(valorMovimientoIds, numero, nombreTitular);
    }

    @Override
    public List<ValorMovimiento> findAllByValorMovimientoIdInAndEstadoNotAndEstadoNotOrderByFechaContableAscOrdenContableAsc(
            List<Long> valorMovimientoIds, String estado1, String estado2) {
        if (valorMovimientoIds == null || valorMovimientoIds.isEmpty()) {
            return List.of();
        }
        return jpaRepository
                .findAllByValorMovimientoIdInAndEstadoNotAndEstadoNotOrderByFechaContableAscOrdenContableAsc(
                        valorMovimientoIds, estado1, estado2)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<ValorMovimiento> findFirstByValorIdAndNumero(Integer valorId, Long numero) {
        return jpaRepository.findFirstByValorIdAndNumero(valorId, numero).map(mapper::toDomain);
    }

    @Override
    public Optional<ValorMovimiento> findFirstByValorIdAndNumeroAndBancariaIdOrigen(
            Integer valorId, Long numero, Long bancariaIdOrigen) {
        return jpaRepository
                .findFirstByValorIdAndNumeroAndBancariaIdOrigen(valorId, numero, bancariaIdOrigen)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<ValorMovimiento> findFirstByFechaContableAndOrdenContable(
            OffsetDateTime fechaContable, Integer ordenContable) {
        return jpaRepository
                .findFirstByFechaContableAndOrdenContable(fechaContable, ordenContable)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsByValorIdAndNumeroAndBancariaIdOrigen(Integer valorId, Long numero, Long bancariaIdOrigen) {
        return jpaRepository.existsByValorIdAndNumeroAndBancariaIdOrigen(valorId, numero, bancariaIdOrigen);
    }

    @Override
    public ValorMovimiento save(ValorMovimiento valorMovimiento) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(valorMovimiento)));
    }

    @Override
    public void deleteByValorMovimientoId(Long valorMovimientoId) {
        jpaRepository.deleteByValorMovimientoId(valorMovimientoId);
    }

    @Override
    public void deleteAllByValorMovimientoIdIn(List<Long> valorMovimientoIds) {
        if (valorMovimientoIds != null && !valorMovimientoIds.isEmpty()) {
            jpaRepository.deleteAllByValorMovimientoIdIn(valorMovimientoIds);
        }
    }

    @Override
    public Optional<Integer> findMaxOrdenContableByFecha(OffsetDateTime fechaContable) {
        return jpaRepository.findFirstByFechaContableOrderByOrdenContableDesc(fechaContable)
                .map(entity -> entity.getOrdenContable());
    }

}