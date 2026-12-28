package um.tesoreria.core.hexagonal.academico.materia.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Materia implements Serializable {

    private static final long serialVersionUID = -1182475046167967672L;

    private Long uniqueId;
    private Integer facultadId;
    private Integer planId;
    private String materiaId;

    @Builder.Default
    private String nombre = "";

    @Builder.Default
    private Byte optativa = 0;

    @Builder.Default
    private Integer virtual = 0;

    @Builder.Default
    private Integer dias = 0;

    @Builder.Default
    private Integer periodoId = 0;

    @Builder.Default
    private Byte especial = 0;

    @Builder.Default
    private Byte taller = 0;

    private String materiaIdReal;

    @Builder.Default
    private Integer curso = 0;

    public String getMateriaKey() {
        return this.facultadId + "." + this.planId + "." + this.materiaId;
    }
}
