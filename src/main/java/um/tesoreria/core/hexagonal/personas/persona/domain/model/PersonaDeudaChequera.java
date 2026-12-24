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
public class PersonaDeudaChequera {

    private BigDecimal personaId;
    private Integer documentoId;
    private Integer facultadId;
    private String facultad;
    private Integer tipochequeraId;
    private String tipochequera;
    private Long chequeraserieId;
    private Integer lectivoId;
    private String lectivo;
    private Integer alternativaId;
    private BigDecimal total;
    private BigDecimal deuda;
    private Integer cuotas;
    private Long chequeraId;
    private OffsetDateTime vencimiento1;
    private BigDecimal importe1;

}
