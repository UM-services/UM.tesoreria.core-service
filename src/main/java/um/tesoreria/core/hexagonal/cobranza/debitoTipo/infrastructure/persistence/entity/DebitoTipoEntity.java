package um.tesoreria.core.hexagonal.cobranza.debitoTipo.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;


@Data
@Entity
@Table(name = "debito_tipo")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class DebitoTipoEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer debitoTipoId;

    private String nombre = "";
}
