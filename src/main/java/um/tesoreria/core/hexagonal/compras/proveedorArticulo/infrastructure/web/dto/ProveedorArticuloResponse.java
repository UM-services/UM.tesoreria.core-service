package um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProveedorArticuloResponse {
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
    private ArticuloProveedorResponse articulo;
}
