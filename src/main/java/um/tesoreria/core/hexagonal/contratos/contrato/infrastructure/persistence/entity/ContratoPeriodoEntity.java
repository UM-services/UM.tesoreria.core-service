package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "contratoperiodo", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"cfp_con_clave", "cfp_anho", "cfp_mes"})})
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContratoPeriodoEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cfp_id")
    private Long contratoPeriodoId;

    @Column(name = "cfp_con_clave")
    private Long contratoId;

    @Builder.Default
    @Column(name = "cfp_anho")
    private Integer anho = 0;

    @Builder.Default
    @Column(name = "cfp_mes")
    private Integer mes = 0;

    @Column(name = "cfp_cfa_id")
    private Long contratoFacturaId;

    @Column(name = "cfp_cch_id")
    private Long contratoChequeId;

    @Builder.Default
    @Column(name = "cfp_importe")
    private BigDecimal importe = BigDecimal.ZERO;

    @Column(name = "marca_temporal")
    private Byte marcaTemporal;

    @OneToOne
    @JoinColumn(name = "cfp_con_clave", insertable = false, updatable = false)
    private ContratoEntity contrato;
}
