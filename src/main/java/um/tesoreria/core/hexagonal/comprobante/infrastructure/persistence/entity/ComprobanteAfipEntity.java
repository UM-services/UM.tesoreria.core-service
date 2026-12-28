package um.tesoreria.core.hexagonal.comprobante.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;

@Data
@Entity
@Table(name = "comprobante_afip")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ComprobanteAfipEntity extends Auditable {

    @Id
    private Integer comprobanteAfipId;
    private String nombre = "";
    private String label = "";

}
