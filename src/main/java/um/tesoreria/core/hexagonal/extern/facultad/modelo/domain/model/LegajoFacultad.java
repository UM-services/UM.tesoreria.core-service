package um.tesoreria.core.hexagonal.extern.facultad.modelo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LegajoFacultad {

    private BigDecimal personaId;
    private Integer documentoId;
    private Integer facultadId;
    private Long legajoId;
    private Integer geograficaId;
    private Long numeroLegajo;
    private Integer lectivoId;
    private OffsetDateTime fecha;
    private Integer planId;
    private Integer carreraId;
    private String contrasenha = "";
    private byte intercambio = 0;

}
