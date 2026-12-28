package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CursoHaberesGeografica {

    private Integer geograficaId;
    private String nombre;
    private Byte sinChequera;
    private LocalDateTime created;
    private LocalDateTime updated;

}
