package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Entity
@Table(name = "chequera_pago_asiento", uniqueConstraints = {@UniqueConstraint(
        columnNames = {"cpa_fac_id", "cpa_tch_id", "cpa_chs_id", "cpa_pro_id", "cpa_alt_id", "cpa_cuo_id", "cpa_orden", "cpa_item"}
)})
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ChequeraPagoAsientoEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "clave")
    private Long chequeraPagoAsientoId;
    private Long chequeraPagoId;
    private Long chequeraPagoReemplazoId;
    private Integer tipoPagoId;
    private OffsetDateTime fecha;
    @Column(name = "cpa_fac_id")
    private Integer facultadId;
    @Column(name = "cpa_tch_id")
    private Integer tipoChequeraId;
    @Column(name = "cpa_chs_id")
    private Long chequeraSerieId;
    @Column(name = "cpa_pro_id")
    private Integer productoId;
    @Column(name = "cpa_alt_id")
    private Integer alternativaId;
    @Column(name = "cpa_cuo_id")
    private Integer cuotaId;
    @Column(name = "cpa_orden")
    private Integer orden;
    @Column(name = "cpa_item")
    private Integer item;
    @Column(name = "cpa_cuenta")
    private BigDecimal cuenta;
    @Column(name = "cpa_debita")
    private byte debita = 0;
    @Column(name = "cpa_importe")
    private BigDecimal importe = BigDecimal.ZERO;

}
