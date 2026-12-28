package um.tesoreria.core.hexagonal.personas.legajo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LegajoKey {
    private String unified;
    private Long legajoId;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer facultadId;
    private Long numerolegajo;
    private OffsetDateTime fecha;
    private Integer lectivoId;
    private Integer planId;
    private Integer carreraId;
    private Byte tienecarrera;
    private Integer geograficaId;
    private String contrasenha;
    private Byte intercambio;
    private LocalDateTime created;
    private LocalDateTime updated;
}
