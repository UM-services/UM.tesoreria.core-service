package um.tesoreria.core.hexagonal.contable.balance.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoReporte {

    private OffsetDateTime fechaContable;
    private Integer ordenContable;
    private Integer comprobanteId;
    private String concepto;
    private Byte debita;
    private BigDecimal importe;
    private Integer proveedorId;
    private Long proveedorMovimientoId;
    private String proveedorRazonSocial;

}
