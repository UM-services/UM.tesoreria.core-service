package um.tesoreria.core.hexagonal.contable.cuenta.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CuentaMensual {
    private BigDecimal cuenta;
    private Integer anho;
    private Integer mes;
    private String nombre;
    private BigDecimal debe;
    private BigDecimal haber;
}
