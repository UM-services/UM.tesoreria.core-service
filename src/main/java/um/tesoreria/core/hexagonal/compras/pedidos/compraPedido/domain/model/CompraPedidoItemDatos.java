package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Datos planos del detalle del pedido que la fachada compone con el slice de ítems. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompraPedidoItemDatos {

    private Integer compraPedidoItemId;
    private Integer compraPedidoId;
    private Integer orden;
    private BigDecimal cantidad;
    private String unidad;
    private String descripcion;
    private String especificaciones;
    private String referenciaWeb;

}
