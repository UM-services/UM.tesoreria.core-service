package um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.IngresoAsiento;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface IngresoAsientoRepository {

    Optional<IngresoAsiento> findByFechaContableAndTipoPagoId(OffsetDateTime fechaContable, Integer tipoPagoId);


    Optional<Integer> findMaxOrdenContableByFecha(OffsetDateTime fechaContable);

}