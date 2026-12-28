package um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in;

import java.time.OffsetDateTime;

public interface GetMaxOrdenContableEntregaUseCase {
    int maxOrdenContable(OffsetDateTime fechaContable);
}
