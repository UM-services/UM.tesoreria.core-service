package um.tesoreria.core.hexagonal.contratos.categoriaContratado.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "categoria_contratado")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CategoriaContratadoEntity extends Auditable {

    @Id
    private Integer categoriaId;

    private String nombre = "";
    private BigDecimal importe = BigDecimal.ZERO;
}
