package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CuentaMovimiento {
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

    private CuentaVinculada cuenta;
    private ProveedorVinculado proveedor;
    private ComprobanteVinculado comprobante;
    private ProveedorMovimientoVinculado proveedorMovimiento;
    private ProveedorMovimientoVinculado ordenPago;
    private TrackVinculado track;
}
