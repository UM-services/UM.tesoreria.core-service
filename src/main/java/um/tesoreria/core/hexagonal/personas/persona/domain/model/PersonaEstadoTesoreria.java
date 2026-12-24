package um.tesoreria.core.hexagonal.personas.persona.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonaEstadoTesoreria {

    private Long tesoreriaEstadoId;
    @Builder.Default
    private Byte manual = 0;
    private OffsetDateTime fechaTope;

}
