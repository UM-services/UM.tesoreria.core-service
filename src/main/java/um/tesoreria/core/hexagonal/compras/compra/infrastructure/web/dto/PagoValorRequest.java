package um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PagoValorRequest(Integer valorId,
                               Long numero,
                               OffsetDateTime fechaEmision,
                               OffsetDateTime fechaEfectivizacion,
                               BigDecimal importe,
                               Long bancariaIdOrigen,
                               String nombreTitular,
                               String cuitTitular,
                               String letras) {
}
