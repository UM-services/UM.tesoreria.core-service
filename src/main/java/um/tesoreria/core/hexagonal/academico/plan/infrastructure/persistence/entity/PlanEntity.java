package um.tesoreria.core.hexagonal.academico.plan.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;
import java.time.OffsetDateTime;

@Data
@Entity
@Table(name = "plan", uniqueConstraints = {@UniqueConstraint(columnNames = {"pla_fac_id", "pla_id"})})
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class PlanEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "clave")
    private Long uniqueId;

    @Column(name = "pla_fac_id")
    private int facultadId;

    @Column(name = "pla_id")
    private int planId;

    @Column(name = "pla_nombre")
    private String nombre = "";

    @Column(name = "pla_fecha")
    private OffsetDateTime fecha;

    @Column(name = "pla_publicar")
    private byte publicar = 0;
}
