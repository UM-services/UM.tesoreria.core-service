package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProveedorMovimiento {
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

    private MovimientoComprobante comprobante;
    private MovimientoProveedor proveedor;
    private MovimientoGeografica geografica;
    private List<MovimientoArticulo> proveedorArticulos;
    private List<PagoAplicado> ordenPagos;
    private LocalDateTime created;
    private LocalDateTime updated;
}
