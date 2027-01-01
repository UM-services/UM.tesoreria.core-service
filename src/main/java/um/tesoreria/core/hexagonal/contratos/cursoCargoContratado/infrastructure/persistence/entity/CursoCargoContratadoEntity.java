package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;

@Data
@Entity
@Table(
        name = "curso_cargo_contratado",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"cursoId", "anho", "mes", "contratoId"})
        }
)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CursoCargoContratadoEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cursoCargoContratadoId = null;

    private Long cursoId = null;
    private Integer anho = 0;
    private Integer mes = 0;
    private Long contratoId = null;
    private BigDecimal personaId = null;
    private Integer documentoId = null;
    private Integer cargoTipoId = null;
    private BigDecimal horasSemanales = BigDecimal.ZERO;
    private BigDecimal horasTotales = BigDecimal.ZERO;
    private Integer designacionTipoId = null;
    private Integer categoriaId = null;
    private Long cursoCargoNovedadId = null;
    private Byte acreditado = 0;

    public String getPeriodo() {
        return this.anho + "." + this.mes;
    }

}
