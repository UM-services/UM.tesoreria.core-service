package um.tesoreria.core.hexagonal.chequera.arancelCalculo.infrastructure.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalcularArancelLoteRequest {

    @NotNull
    private Integer anioAcademico;

    @NotNull
    private Integer responsableAcademicaId;

    private Integer ubicacionId;

    @NotEmpty
    @Valid
    private List<ArancelAlumnoRequest> alumnos;
}
