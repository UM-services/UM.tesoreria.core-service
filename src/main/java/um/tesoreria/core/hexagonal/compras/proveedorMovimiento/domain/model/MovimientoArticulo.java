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
public class MovimientoArticulo {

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

}
