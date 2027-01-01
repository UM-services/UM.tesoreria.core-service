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
public class CotizacionAdjudicacionDatos {

    private Long compraAdjudicacionId;
    private Long compraCotizacionId;
    private Long compraCotizacionProveedorId;
    private Integer proveedorAdjudicadoId;
    private BigDecimal monto;
    private boolean adjudicada;

}
