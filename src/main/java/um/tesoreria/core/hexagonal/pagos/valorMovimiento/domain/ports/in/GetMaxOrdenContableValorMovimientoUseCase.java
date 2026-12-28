package um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in;

import java.time.OffsetDateTime;

public interface GetMaxOrdenContableValorMovimientoUseCase {
    int maxOrdenContable(OffsetDateTime fechaContable);
}
