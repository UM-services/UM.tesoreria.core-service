package um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.IngresoAsiento;

import java.time.OffsetDateTime;

public interface IngresoAsientoUseCase {

    IngresoAsiento findByUnique(OffsetDateTime fechaContable, Integer tipoPagoId);

}
