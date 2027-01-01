package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Renglón de factura de compra resuelto con el nombre del artículo para impresión y filtros. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProveedorArticuloCompra {
    private Long proveedorMovimientoId;
    private Integer orden;
    private Long articuloId;
    private String articuloNombre;
    private String concepto;
    private BigDecimal cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal precioFinal;
    private BigDecimal entregado;
    private BigDecimal asignado;
}
