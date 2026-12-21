package um.tesoreria.core.hexagonal.extern.facultad.modelo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreInscripcionFacultad {

    private Long preinscripcionId;
    private Integer facultadId;
    private Integer lectivoId;
    private Integer geograficaId;
    private Integer turnoId;
    private BigDecimal personaId;
    private Integer documentoId;
    private OffsetDateTime fecha;
    private String chequera;
    private String observaciones;
    private String barras;

    public String getPersonaKey() {
        return String.valueOf(personaId) + "." + documentoId;
    }

}
