package um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;

import java.util.Optional;

public interface GetValorMovimientoByNumeroUseCase {

    Optional<ValorMovimiento> getValorMovimientoByNumero(Integer valorId, Long numero);
}
