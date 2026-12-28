package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.web.dto;

import lombok.*;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.ComprobanteVinculado;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaVinculada;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.ProveedorMovimientoVinculado;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.ProveedorVinculado;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.TrackVinculado;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CuentaMovimientoResponse {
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
