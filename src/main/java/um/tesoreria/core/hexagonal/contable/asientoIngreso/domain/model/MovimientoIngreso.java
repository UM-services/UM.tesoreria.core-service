package um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoIngreso {
    private Long cuentaMovimientoId;
    private BigDecimal numeroCuenta;
    private String cuentaNombre;
    private Byte debita;
    private Integer comprobanteId;
    private String concepto;
    private BigDecimal importe;
}
