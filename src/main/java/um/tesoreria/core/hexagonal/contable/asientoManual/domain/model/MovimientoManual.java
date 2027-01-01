package um.tesoreria.core.hexagonal.contable.asientoManual.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoManual {
    private BigDecimal numeroCuenta;
    private Byte debita;
    private BigDecimal importe;
    private Integer comprobanteId;
    private String cuentaNombre;
}
