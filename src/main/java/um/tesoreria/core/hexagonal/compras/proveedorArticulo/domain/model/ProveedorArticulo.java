package um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Detalle de factura de compra (tabla {@code movprov_detallefactura}).
 * El artículo se referencia por {@code articuloId}; los datos descriptivos se resuelven
 * mediante el puerto público de {@code compras/articulo}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProveedorArticulo {

    private Long proveedorArticuloId;
    private Long proveedorMovimientoId;
    private Integer orden;
    private Long articuloId;
    private BigDecimal cantidad;
    private String concepto;
    private BigDecimal precioUnitario;
    private BigDecimal precioFinal;
    private BigDecimal entregado;
    private BigDecimal asignado;

    private String articuloNombre;
    private Byte articuloDirecto;

    public ProveedorArticulo(Long proveedorArticuloId, Long proveedorMovimientoId, Integer orden, Long articuloId,
                             BigDecimal cantidad, String concepto, BigDecimal precioUnitario, BigDecimal precioFinal,
                             BigDecimal entregado, BigDecimal asignado) {
        this(proveedorArticuloId, proveedorMovimientoId, orden, articuloId, cantidad, concepto, precioUnitario,
                precioFinal, entregado, asignado, null, null);
    }


    public Long proveedorArticuloId() { return proveedorArticuloId; }
    public Long proveedorMovimientoId() { return proveedorMovimientoId; }
    public Integer orden() { return orden; }
    public Long articuloId() { return articuloId; }
    public BigDecimal cantidad() { return cantidad; }
    public String concepto() { return concepto; }
    public BigDecimal precioUnitario() { return precioUnitario; }
    public BigDecimal precioFinal() { return precioFinal; }
    public BigDecimal entregado() { return entregado; }
    public BigDecimal asignado() { return asignado; }
    public String articuloNombre() { return articuloNombre; }
    public Byte articuloDirecto() { return articuloDirecto; }

    public ProveedorArticulo withArticulo(String nombre, Byte directo) {
        return new ProveedorArticulo(proveedorArticuloId, proveedorMovimientoId, orden, articuloId, cantidad,
                concepto, precioUnitario, precioFinal, entregado, asignado, nombre, directo);
    }
}
