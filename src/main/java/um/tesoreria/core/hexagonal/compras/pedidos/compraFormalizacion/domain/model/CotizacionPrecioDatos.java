package um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model;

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
public class CotizacionPrecioDatos {

    private Long compraCotizacionItemId;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;
    private String marca;

}
