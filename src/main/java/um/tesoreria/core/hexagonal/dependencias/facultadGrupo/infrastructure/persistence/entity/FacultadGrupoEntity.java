package um.tesoreria.core.hexagonal.dependencias.facultadGrupo.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;


@Data
@Entity
@Table(name = "facultad_grupo")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class FacultadGrupoEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer facultadGrupoId;

    private Integer facultadId;
    private Integer grupo;
}
