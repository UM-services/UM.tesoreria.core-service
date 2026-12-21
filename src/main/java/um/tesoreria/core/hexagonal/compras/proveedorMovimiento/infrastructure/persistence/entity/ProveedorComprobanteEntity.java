package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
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
@Table(
        name = "movprov_detallecomprobantes",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"opc_orp_id", "opc_mvp_id"})}
)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class ProveedorComprobanteEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "opc_id")
    private Long proveedorComprobanteId;

    @Column(name = "opc_orp_id")
    private Long proveedorMovimientoIdOrdenPago;

    @Column(name = "opc_mvp_id")
    private Long proveedorMovimientoIdComprobante;

    @Builder.Default
    @Column(name = "opc_importe")
    private BigDecimal importe = BigDecimal.ZERO;

    @Builder.Default
    private Byte trazaContable = 0;
}
