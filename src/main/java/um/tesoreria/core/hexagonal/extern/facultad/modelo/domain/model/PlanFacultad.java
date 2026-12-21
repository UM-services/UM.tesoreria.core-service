package um.tesoreria.core.hexagonal.extern.facultad.modelo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanFacultad {

    private Integer facultadId;
    private Integer planId;
    private Long uniqueId;
    private String nombre;
    private OffsetDateTime fecha;
    private byte publicar = 0;
    private Integer semanas;

    public String getPlanKey() {
        return String.valueOf(facultadId) + "." + planId;
    }

}
