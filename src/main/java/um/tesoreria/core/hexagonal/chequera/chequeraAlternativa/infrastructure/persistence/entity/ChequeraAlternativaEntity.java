package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;


@Data
@Entity
@Table(name = "chequera_alternativa", uniqueConstraints = {@UniqueConstraint(columnNames = {"cha_fac_id", "cha_tch_id", "cha_chs_id", "cha_pro_id", "cha_alt_id"})})
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ChequeraAlternativaEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cha_id")
    private Long chequeraAlternativaId;

    @Column(name = "cha_fac_id")
    private Integer facultadId;

    @Column(name = "cha_tch_id")
    private Integer tipoChequeraId;

    @Column(name = "cha_chs_id")
    private Long chequeraSerieId;

    @Column(name = "cha_pro_id")
    private Integer productoId;

    @Column(name = "cha_alt_id")
    private Integer alternativaId;

    @Column(name = "cha_titulo")
    private String titulo = "";

    @Column(name = "cha_cuotas")
    private int cuotas = 0;
}
