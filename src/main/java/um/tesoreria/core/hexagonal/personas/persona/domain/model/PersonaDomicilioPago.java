package um.tesoreria.core.hexagonal.personas.persona.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonaDomicilioPago {

    @Builder.Default
    private String emailPersonal = "";
    @Builder.Default
    private String emailInstitucional = "";

}
