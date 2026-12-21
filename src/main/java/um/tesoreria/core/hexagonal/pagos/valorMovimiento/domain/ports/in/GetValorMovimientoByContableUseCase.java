package um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface GetValorMovimientoByContableUseCase {

    Optional<ValorMovimiento> getValorMovimientoByContable(OffsetDateTime fechaContable, Integer ordenContable);
}
