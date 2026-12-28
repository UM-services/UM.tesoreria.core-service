package um.tesoreria.core.hexagonal.personas.persona.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonaLegajoFacultad {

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
    @Builder.Default
    private String contrasenha = "";
    @Builder.Default
    private byte intercambio = 0;

}
