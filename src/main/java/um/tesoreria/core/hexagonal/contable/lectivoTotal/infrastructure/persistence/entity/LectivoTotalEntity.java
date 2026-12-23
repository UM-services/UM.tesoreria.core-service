package um.tesoreria.core.hexagonal.contable.lectivoTotal.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "lectivo_total", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"let_fac_id", "let_lec_id", "let_tch_id", "let_pro_id"})
})
public class LectivoTotalEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "lectivototal_id")
    private Long lectivoTotalId;

    @Column(name = "let_fac_id")
    private Integer facultadId;

    @Column(name = "let_lec_id")
    private Integer lectivoId;

    @Column(name = "let_tch_id")
    private Integer tipoChequeraId;

    @Column(name = "let_pro_id")
    private Integer productoId;

    @Column(name = "let_total")
    @Builder.Default
    private BigDecimal total = BigDecimal.ZERO;

}
