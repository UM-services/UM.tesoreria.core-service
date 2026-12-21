package um.tesoreria.core.hexagonal.contable.contabilidad.domain.model;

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
public class CuentaMovimientoData {

    private Long cuentaMovimientoId;
    private OffsetDateTime fechaContable;
    private Integer ordenContable;
    private Integer item;
    private BigDecimal numeroCuenta;
    private Byte debita;
    private Integer comprobanteId;
    private String concepto;
    private BigDecimal importe;
    private Integer proveedorId;
    private Integer numeroAnulado;
    private Integer version;
    private Long proveedorMovimientoId;
    private Long proveedorMovimientoIdOrdenPago;
    private Byte apertura;
    private Long trackId;

}
