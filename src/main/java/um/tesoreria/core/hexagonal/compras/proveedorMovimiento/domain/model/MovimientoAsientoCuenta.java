package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoAsientoCuenta {

    private BigDecimal numeroCuenta;
    private String cuentaNombre;
    private Byte debita;
    private BigDecimal importe;

}
