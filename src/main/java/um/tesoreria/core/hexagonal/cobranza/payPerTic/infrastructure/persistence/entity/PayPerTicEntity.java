package um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "paypertic")
public class PayPerTicEntity extends Auditable {

    @Id
    @Column(name = "paypertic_id")
    private String payperticId;

    @Column(name = "external_transaction_id")
    private String externaltransactionId;

    @Column(name = "concept_id")
    private String conceptId;

    @Column(name = "concept_description")
    private String conceptdescription;

    @Column(name = "payer_name")
    private String payername;

    @Column(name = "payer_email")
    private String payeremail;

    @Column(name = "payer_number_id")
    private String payernumberId;

    @Column(name = "upload_date")
    private OffsetDateTime uploaddate;

    @Column(name = "due_date")
    private OffsetDateTime duedate;

    @Column(name = "payment_date")
    private OffsetDateTime paymentdate;

    @Column(name = "accreditation_date")
    private OffsetDateTime accreditationdate;

    @Column(name = "amount")
    @Builder.Default
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "arancel_recaudacion")
    @Builder.Default
    private BigDecimal arancelrecaudacion = BigDecimal.ZERO;

    @Column(name = "iva_servicio")
    @Builder.Default
    private BigDecimal ivaservicio = BigDecimal.ZERO;

    @Column(name = "costo_medio_pago")
    @Builder.Default
    private BigDecimal costomediopago = BigDecimal.ZERO;

    @Column(name = "costo_financiacion")
    @Builder.Default
    private BigDecimal costofinanciacion = BigDecimal.ZERO;

    @Column(name = "otros_costos")
    @Builder.Default
    private BigDecimal otroscostos = BigDecimal.ZERO;

    @Column(name = "impuestos_refacturacion")
    @Builder.Default
    private BigDecimal impuestosrefacturacion = BigDecimal.ZERO;

    @Column(name = "total_factura")
    @Builder.Default
    private BigDecimal totalfactura = BigDecimal.ZERO;

    @Column(name = "sheet")
    private String sheet;

    @Column(name = "importado")
    @Builder.Default
    private Byte importado = 0;

}
