package um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.in;

import java.time.OffsetDateTime;
import java.util.List;

import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosLinea;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosResultado;

/**
 * Registra (o reemplaza) el asiento de sueldos de una fecha.
 *
 * <p>Paridad con el legacy de haberes: borra las líneas del comprobante de asiento de la fecha y
 * el orden indicados y las reinserta. Si {@code numero} es nulo reserva el próximo orden con el
 * asignador. Nunca duplica y es idempotente para el mismo {@code (fecha, numero)}.</p>
 */
public interface RegistrarAsientoSueldosUseCase {

    AsientoSueldosResultado registrar(OffsetDateTime fecha, Integer numero, String vinculo,
            String concepto, List<AsientoSueldosLinea> lineas);
}
