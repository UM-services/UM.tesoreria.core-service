package um.tesoreria.core.hexagonal.personas.persona.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonaDatosPago {

    private BigDecimal personaId;
    private Integer documentoId;
    @Builder.Default
    private String apellido = "";
    @Builder.Default
    private String nombre = "";

}
