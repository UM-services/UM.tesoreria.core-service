package um.tesoreria.core.hexagonal.chequera.arancelCalculo.infrastructure.web.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelAlumnoResponse {
    private Integer alumno;
    private Integer persona;
    private ArancelCalculoResponse.SemestreResponse semestre1;
    private ArancelCalculoResponse.SemestreResponse semestre2;
    private List<String> advertencias;
}
