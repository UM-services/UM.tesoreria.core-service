package um.tesoreria.core.hexagonal.modulo.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;


@Data
@Entity
@Table(name = "modulo")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ModuloEntity extends Auditable {

    @Id
    @Column(name = "mod_id")
    private Integer moduloId;

    @Column(name = "mod_nombre")
    private String nombre = "";
}
