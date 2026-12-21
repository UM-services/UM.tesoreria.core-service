package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Data
@Builder
public class CuentaMovimientoAsientoResponse {
    private Long cuentaMovimientoId;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime fechaContable;
    private Integer ordenContable;
    private String asiento;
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
    private LocalDateTime created;
    private LocalDateTime updated;
    private Object cuenta;
    private Object proveedor;
    private Object comprobante;
    private Object proveedorMovimiento;
    private Object ordenPago;
}
