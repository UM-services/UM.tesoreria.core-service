package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrdenPagoEntregado {
    private Long ordenPagoId;
    private BigDecimal entregado;
}
