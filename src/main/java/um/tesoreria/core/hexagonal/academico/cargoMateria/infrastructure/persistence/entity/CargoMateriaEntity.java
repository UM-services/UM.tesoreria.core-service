package um.tesoreria.core.hexagonal.academico.cargoMateria.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;


@Data
@Entity
@Table(name = "cargomateria")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CargoMateriaEntity extends Auditable {

    @Id
    @Column(name = "cam_id")
    private Integer cargomateriaId;

    @Column(name = "cam_nombre")
    private String nombre = "";

    @Column(name = "cam_precedencia")
    private int precedencia = 0;
}
