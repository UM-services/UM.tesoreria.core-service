package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.Formula;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Vista propia de `movprov` para el listado y la edición de órdenes de pago. Mapea sólo las
 * columnas que el listado muestra, con los mismos nombres que `ProveedorMovimientoEntity`;
 * con {@code @DynamicUpdate} un guardado actualiza sólo las columnas modificadas (beneficiario y
 * concepto) y nunca las contables.
 */
@Getter
@Setter
@Entity
@DynamicUpdate
@Table(name = "movprov")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrdenPagoConsultaEntity extends Auditable {

    @Id
    @Column(name = "mvp_id")
    private Long proveedorMovimientoId;

    @Column(name = "mvp_prv_id", updatable = false)
    private Integer proveedorId;

    @Column(name = "mvp_nombrebeneficiario")
    private String nombreBeneficiario;

    @Column(name = "mvp_tco_id", updatable = false)
    private Integer comprobanteId;

    @Column(name = "mvp_fechacomprob", updatable = false)
    private OffsetDateTime fechaComprobante;

    @Column(name = "mvp_prefijo", updatable = false)
    private Integer prefijo;

    @Column(name = "mvp_nrocomprob", updatable = false)
    private Long numeroComprobante;

    @Column(name = "mvp_importe", updatable = false)
    private BigDecimal importe;

    @Column(name = "mvp_concepto")
    private String concepto;

    @Column(name = "mvp_anulado", updatable = false)
    private OffsetDateTime fechaAnulacion;

    @Column(updatable = false)
    private Integer geograficaId;

    @Formula("(select p.prv_razon from proveedores p where p.prv_id = mvp_prv_id)")
    private String proveedor;
}
