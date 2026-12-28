package um.tesoreria.core.hexagonal.dependencias.dependencia.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;
import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "dependencia")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DependenciaEntity extends Auditable {

    @Id
    private Integer dependenciaId;

    @Builder.Default
    private String nombre = "";

    @Builder.Default
    private String acronimo = "";

    private Integer facultadId;

    private Integer geograficaId;

    private BigDecimal cuentaHonorariosPagar;

    public String getSedeKey() {
        return this.facultadId.toString() + "." + this.geograficaId;
    }

}
