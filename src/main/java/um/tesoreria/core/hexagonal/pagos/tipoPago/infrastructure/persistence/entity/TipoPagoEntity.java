package um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;


@Data
@Entity
@Table(name = "tipopago")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class TipoPagoEntity extends Auditable {

    @Id
    @Column(name = "tpa_id")
    private Integer tipoPagoId;

    @Column(name = "tpa_nombre")
    private String nombre = "";
}
