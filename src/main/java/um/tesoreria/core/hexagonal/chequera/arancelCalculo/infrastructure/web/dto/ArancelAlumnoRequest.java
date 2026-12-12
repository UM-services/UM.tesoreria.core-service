package um.tesoreria.core.hexagonal.chequera.arancelCalculo.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelAlumnoRequest {

    @NotNull
    private Integer alumno;

    private Integer persona;

    private String documento;

    private Integer planVersion;
}
