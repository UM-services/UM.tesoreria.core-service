package um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Traza de asignación de un artículo de factura a un track contable (tabla
 * {@code proveedor_articulo_track}). Sólo guarda IDs de otros slices.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProveedorArticuloTrack {
    private Long proveedorArticuloTrackId;
    private Long proveedorMovimientoId;
    private Long proveedorArticuloId;
    private Long trackId;
    @Builder.Default
    private BigDecimal importe = BigDecimal.ZERO;
}
