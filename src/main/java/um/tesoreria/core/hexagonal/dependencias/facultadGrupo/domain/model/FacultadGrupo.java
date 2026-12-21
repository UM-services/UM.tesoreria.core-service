package um.tesoreria.core.hexagonal.dependencias.facultadGrupo.domain.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacultadGrupo {
    private Integer facultadGrupoId;
    private Integer facultadId;
    private Integer grupo;
}
