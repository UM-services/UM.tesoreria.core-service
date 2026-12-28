package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Crea el contexto de Mercado Pago de una reserva de vacante y lo persiste. Debe ejecutarse
 * dentro de la transacción de registro de la reserva: la fila tiene que quedar commiteada antes
 * de pedirle la preferencia a Mercado Pago, porque el servicio de Mercado Pago actualiza el
 * contexto por callback HTTP.
 */
public interface CreateReservaVacanteContextUseCase {

    Long create(UUID reservaVacanteId, OffsetDateTime vencimiento, BigDecimal importe);

}
