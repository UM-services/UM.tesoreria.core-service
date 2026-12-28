package um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in;

import java.time.OffsetDateTime;

public interface GetMaxOrdenContableAsientoIngresoUseCase {
    int maxOrdenContable(OffsetDateTime fechaContable);
}
