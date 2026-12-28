package um.tesoreria.core.hexagonal.pagos.pago.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemAsiento {

    private OffsetDateTime fecha;
    private BigDecimal numeroCuenta;
    private Byte debita;
    private BigDecimal importe;
}
