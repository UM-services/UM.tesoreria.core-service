package um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.model;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelTipoLectivo {

    private String unified;
    private Integer arancelTipoId;
    private String descripcion;
    private Integer lectivoId;
    private LocalDateTime created;
    private LocalDateTime updated;

}
