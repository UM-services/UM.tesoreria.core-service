package um.tesoreria.core.hexagonal.extern.facultad.modelo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreTurnoFacultad {

    private Long uniqueId;
    private Integer facultadId;
    private Integer lectivoId;
    private Integer geograficaId;
    private Integer turnoId;
    private String nombre;
    private OffsetDateTime inicio;
    private OffsetDateTime fin;

    public String getKey() {
        return String.valueOf(facultadId) + "." + lectivoId + "." + geograficaId + "." + turnoId;
    }

}
