package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

/**
 * Vista {@code vw_cuenta_movimiento_asiento}. Las referencias asociadas se exponen como objetos
 * resueltos por el adaptador mediante los puertos públicos de cada slice.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CuentaMovimientoAsiento {
    private Long cuentaMovimientoId;
    private OffsetDateTime fechaContable;
    private Integer ordenContable;
    private String asiento;
    private Integer item;
    private BigDecimal numeroCuenta;
    @Builder.Default
    private Byte debita = 0;
    private Integer comprobanteId;
    private String concepto;
    @Builder.Default
    private BigDecimal importe = BigDecimal.ZERO;
    private Integer proveedorId;
    @Builder.Default
    private Integer numeroAnulado = 0;
    @Builder.Default
    private Integer version = 0;
    private Long proveedorMovimientoId;
    private Long proveedorMovimientoIdOrdenPago;
    @Builder.Default
    private Byte apertura = 0;
    private LocalDateTime created;
    private LocalDateTime updated;
    private Object cuenta;
    private Object proveedor;
    private Object comprobante;
    private Object proveedorMovimiento;
    private Object ordenPago;
}
