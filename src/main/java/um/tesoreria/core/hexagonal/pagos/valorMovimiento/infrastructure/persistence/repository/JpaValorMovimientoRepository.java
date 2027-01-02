package um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.persistence.entity.ValorMovimientoEntity;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaValorMovimientoRepository extends JpaRepository<ValorMovimientoEntity, Long>,
        JpaValorMovimientoRepositoryCustom {

    List<ValorMovimientoEntity> findAllByValorMovimientoIdInOrderByValorMovimientoIdAsc(
            List<Long> valorMovimientoIds);

    List<ValorMovimientoEntity> findAllByValorMovimientoIdInAndEstadoNotAndEstadoNotOrderByFechaContableAscOrdenContableAsc(
            List<Long> valorMovimientoIds, String estado1, String estado2);

    Optional<ValorMovimientoEntity> findFirstByValorIdAndNumero(Integer valorId, Long numero);

    Optional<ValorMovimientoEntity> findFirstByValorIdAndNumeroAndBancariaIdOrigen(
            Integer valorId, Long numero, Long bancariaIdOrigen);

    Optional<ValorMovimientoEntity> findFirstByFechaContableAndOrdenContable(
            OffsetDateTime fechaContable, Integer ordenContable);

    Optional<ValorMovimientoEntity> findFirstByFechaContableOrderByOrdenContableDesc(
            OffsetDateTime fechaContable);

    boolean existsByValorIdAndNumeroAndBancariaIdOrigen(Integer valorId, Long numero, Long bancariaIdOrigen);

    void deleteByValorMovimientoId(Long valorMovimientoId);

    void deleteAllByValorMovimientoIdIn(List<Long> valorMovimientoIds);
}
