package um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PedidoItemDatos {

    private Integer compraPedidoItemId;
    private Integer compraPedidoId;
    private Integer orden;
    private String unidad;
    private String descripcion;
    private String especificaciones;

}
