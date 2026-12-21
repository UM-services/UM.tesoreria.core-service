package um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.model.BancoMovimiento;

import java.util.Optional;

public interface GetBancoMovimientoByValorMovimientoIdUseCase {

    Optional<BancoMovimiento> getBancoMovimientoByValorMovimientoId(Long valorMovimientoId);
}
