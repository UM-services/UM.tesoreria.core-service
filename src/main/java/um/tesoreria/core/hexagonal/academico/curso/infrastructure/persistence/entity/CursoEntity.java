package um.tesoreria.core.hexagonal.academico.curso.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;


@Data
@Entity
@Table(name = "curso")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CursoEntity extends Auditable {

    @Id
    @Column(name = "cur_id")
    private Integer cursoId;

    @Column(name = "cur_nombre")
    private String nombre;

    private Integer claseChequeraId;
}
