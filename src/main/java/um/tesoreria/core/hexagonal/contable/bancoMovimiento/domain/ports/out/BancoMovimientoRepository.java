package um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.model.BancoMovimiento;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface BancoMovimientoRepository {

    Optional<BancoMovimiento> findByBancoMovimientoId(Long bancoMovimientoId);

    Optional<BancoMovimiento> findByValorMovimientoId(Long valorMovimientoId);

    Optional<BancoMovimiento> findByBancariaIdAndFechaOrderByOrdenDesc(Long bancariaId, OffsetDateTime fecha);

    BancoMovimiento save(BancoMovimiento bancoMovimiento);

    void deleteByBancoMovimientoId(Long bancoMovimientoId);

    void deleteAllByBancoMovimientoIdIn(List<Long> bancoMovimientoIds);
}
