package um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelCalculo {
    private ArancelCalculoSemestre semestre1;
    private ArancelCalculoSemestre semestre2;
    private List<String> advertencias;
}
