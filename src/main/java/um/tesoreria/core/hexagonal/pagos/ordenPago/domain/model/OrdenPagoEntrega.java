package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model;

import java.time.OffsetDateTime;

public record OrdenPagoEntrega(Long entregaId, OffsetDateTime fecha, Integer ubicacionId, String recibe,
                              String observacion, OffsetDateTime fechaContable, Integer ordenContable, Byte anulada,
                              String tipo, Long trackId) {
}
