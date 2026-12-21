package um.tesoreria.core.hexagonal.academico.materia.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MateriaResponse {

    private Long uniqueId;
    private Integer facultadId;
    private Integer planId;
    private String materiaId;
    private String nombre;
    private Byte optativa;
    private Integer virtual;
    private Integer dias;
    private Integer periodoId;
    private Byte especial;
    private Byte taller;
    private String materiaIdReal;
    private Integer curso;
}
