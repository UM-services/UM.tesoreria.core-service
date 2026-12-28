package um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "proveedor_articulo_track")
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProveedorArticuloTrackEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "proveedor_articulo_track_id")
    private Long proveedorArticuloTrackId;

    @Column(name = "proveedor_movimiento_id")
    private Long proveedorMovimientoId;

    @Column(name = "proveedor_articulo_id")
    private Long proveedorArticuloId;

    @Column(name = "track_id")
    private Long trackId;

    @Builder.Default
    @Column(name = "importe")
    private BigDecimal importe = BigDecimal.ZERO;
}
