package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProveedorMovimientoVinculado {
    private Long proveedorMovimientoId;
    private Integer proveedorId;
    private String nombreBeneficiario;
    private Integer comprobanteId;
    private OffsetDateTime fechaComprobante;
    private OffsetDateTime fechaVencimiento;
    private Integer prefijo;
    private Long numeroComprobante;
    private BigDecimal netoSinDescuento;
    private BigDecimal descuento;
    private BigDecimal neto;
    private BigDecimal importe;
    private BigDecimal cancelado;
    private OffsetDateTime fechaContable;
    private Integer ordenContable;
    private String concepto;
    private OffsetDateTime fechaAnulacion;
    private Byte conCargo;
    private Byte solicitaFactura;
    private Integer geograficaId;

    private Object comprobante;
    private Object proveedor;
    private Object geografica;
    private Object proveedorArticulos;
    private Object ordenPagos;
    private LocalDateTime created;
    private LocalDateTime updated;
}
