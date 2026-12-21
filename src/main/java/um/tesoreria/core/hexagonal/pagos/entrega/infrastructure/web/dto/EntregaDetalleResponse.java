package um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntregaDetalleResponse {
    private Long entregaDetalleId;
    private Long entregaId;
    private Long articuloId;
    private Long proveedorMovimientoId;
    private Integer orden;
    private String concepto;
    private BigDecimal cantidad;
    private Long trackId;
    private Long proveedorArticuloId;
}
