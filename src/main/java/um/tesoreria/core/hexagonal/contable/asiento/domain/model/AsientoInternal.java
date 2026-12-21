package um.tesoreria.core.hexagonal.contable.asiento.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AsientoInternal {

    private java.time.OffsetDateTime fechaContable;

    private int ordenContable;
    private BigDecimal debe = BigDecimal.ZERO;
    private BigDecimal haber = BigDecimal.ZERO;

}
