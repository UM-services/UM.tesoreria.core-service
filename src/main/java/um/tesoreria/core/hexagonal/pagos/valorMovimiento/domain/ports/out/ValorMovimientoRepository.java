package um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out;

import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface ValorMovimientoRepository {

    Optional<ValorMovimiento> findById(Long valorMovimientoId);

    List<ValorMovimiento> findAllByIdIn(List<Long> valorMovimientoIds);

    List<Long> findIds(List<Long> valorMovimientoIds, Long numero, String nombreTitular);

    List<ValorMovimiento> findAllByValorMovimientoIdInAndEstadoNotAndEstadoNotOrderByFechaContableAscOrdenContableAsc(
            List<Long> valorMovimientoIds, String estado1, String estado2);

    Optional<ValorMovimiento> findFirstByValorIdAndNumero(Integer valorId, Long numero);

    Optional<ValorMovimiento> findFirstByValorIdAndNumeroAndBancariaIdOrigen(
            Integer valorId, Long numero, Long bancariaIdOrigen);

    Optional<ValorMovimiento> findFirstByFechaContableAndOrdenContable(
            OffsetDateTime fechaContable, Integer ordenContable);

    boolean existsByValorIdAndNumeroAndBancariaIdOrigen(Integer valorId, Long numero, Long bancariaIdOrigen);

    ValorMovimiento save(ValorMovimiento valorMovimiento);

    void deleteByValorMovimientoId(Long valorMovimientoId);

    void deleteAllByValorMovimientoIdIn(List<Long> valorMovimientoIds);

    Optional<Integer> findMaxOrdenContableByFecha(OffsetDateTime fechaContable);

}