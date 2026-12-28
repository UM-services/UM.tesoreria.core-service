package um.tesoreria.core.hexagonal.compras.compra.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AsignacionCosto implements Serializable {

    @Serial
    private static final long serialVersionUID = -1663996814534996127L;

    private ProveedorMovimientoDto proveedorMovimiento;
    private ProveedorArticuloDto proveedorArticulo;
    private ArticuloDto articulo;
    private ComprobanteDto comprobante;
    private UbicacionArticuloDto ubicacionArticulo;
    private BigDecimal importe;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProveedorMovimientoDto implements Serializable {
        private Long proveedorMovimientoId;
        private Integer proveedorId;
        private Integer prefijo;
        private Long numeroComprobante;
        private OffsetDateTime fechaComprobante;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProveedorArticuloDto implements Serializable {
        private Long proveedorArticuloId;
        private Long proveedorMovimientoId;
        private Integer orden;
        private Long articuloId;
        private String concepto;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArticuloDto implements Serializable {
        private Long articuloId;
        private String nombre;
        private BigDecimal numeroCuenta;
        private Byte directo;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ComprobanteDto implements Serializable {
        private Integer comprobanteId;
        private String descripcion;
        private Byte debita;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UbicacionArticuloDto implements Serializable {
        private Long ubicacionArticuloId;
        private Integer ubicacionId;
        private Long articuloId;
        private BigDecimal numeroCuenta;
    }
}
