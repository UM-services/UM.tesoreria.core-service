package um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonaBeneficiario {

    private Long personaBeneficiarioId;
    private Long personaUniqueId;
    private BigDecimal documento;
    @Builder.Default
    private String apellidoNombre = "";
    private String cuit;
    private String cbu;
    private LocalDateTime created;
    private LocalDateTime updated;
    private PersonaBeneficiarioPersona persona;

}
