package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;


@Data
@Entity
@Table(name = "lectivo_alternativa", uniqueConstraints = {@UniqueConstraint(columnNames = {"lea_fac_id", "lea_lec_id", "lea_tch_id", "lea_pro_id", "lea_alt_id"})})
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class LectivoAlternativaEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "lea_id")
    private Long lectivoAlternativaId;

    @Column(name = "lea_fac_id")
    private Integer facultadId;

    @Column(name = "lea_lec_id")
    private Integer lectivoId;

    @Column(name = "lea_tch_id")
    private Integer tipoChequeraId;

    @Column(name = "lea_pro_id")
    private Integer productoId;

    @Column(name = "lea_alt_id")
    private Integer alternativaId;

    @Column(name = "lea_titulo")
    private String titulo = "";

    @Column(name = "lea_cuotas")
    private Integer cuotas = 0;

    @Column(name = "lea_descpterm")
    private Integer descuentoPagoTermino = 0;
}
