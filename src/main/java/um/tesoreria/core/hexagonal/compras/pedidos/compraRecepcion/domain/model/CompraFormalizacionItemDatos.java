package um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.domain.model;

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
public class CompraFormalizacionItemDatos {

    private Long compraFormalizacionItemId;
    private Integer compraPedidoItemId;
    private Integer orden;
    private BigDecimal cantidad;
    private String unidad;
    private String descripcion;
    private String especificaciones;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;
    private String marca;

}
