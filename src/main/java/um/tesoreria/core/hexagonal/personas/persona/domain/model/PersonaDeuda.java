package um.tesoreria.core.hexagonal.personas.persona.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonaDeuda {

    private BigDecimal personaId;
    private Integer documentoId;
    private Integer cuotas;
    private BigDecimal deuda;
    private List<PersonaDeudaChequera> deudas;
    private List<PersonaVencimiento> vencimientos;

}
