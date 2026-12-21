package um.tesoreria.core.hexagonal.pagos.entrega.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntregaDetalle {
    private Long entregaDetalleId;
    private Long entregaId;
    private Long articuloId;
    private Long proveedorMovimientoId;
    @Builder.Default
    private Integer orden = 0;
    @Builder.Default
    private String concepto = "";
    @Builder.Default
    private BigDecimal cantidad = BigDecimal.ZERO;
    private Long trackId;
    private Long proveedorArticuloId;

    public Long entregaDetalleId() { return entregaDetalleId; }
    public Long entregaId() { return entregaId; }
    public Long articuloId() { return articuloId; }
    public Long proveedorMovimientoId() { return proveedorMovimientoId; }
    public Integer orden() { return orden; }
    public String concepto() { return concepto; }
    public BigDecimal cantidad() { return cantidad; }
    public Long trackId() { return trackId; }
    public Long proveedorArticuloId() { return proveedorArticuloId; }
}
