package um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;


@Data
@Entity
@Table(name = "carrera_chequera", uniqueConstraints = {@UniqueConstraint(columnNames = {"lectivoId", "facultadId", "planId", "carreraId", "claseChequeraId", "curso", "geograficaId"})})
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CarreraChequeraEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long carreraChequeraId;

    private Integer facultadId;
    private Integer lectivoId;
    private Integer planId;
    private Integer carreraId;
    private Integer claseChequeraId;
    private int curso = 0;
    private Integer geograficaId;
    private Integer tipoChequeraId;
}
