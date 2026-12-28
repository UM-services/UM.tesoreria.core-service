package um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.Entrega;

import java.time.OffsetDateTime;

public interface UpdateEntregaAsientoUseCase {

    Entrega updateAsiento(Entrega entrega);

    Entrega updateAsiento(Long entregaId, OffsetDateTime fechaContable, Integer ordenContable);
}
