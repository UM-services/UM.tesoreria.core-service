package um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelTipoLectivoResponse {

    private String unified;
    private Integer arancelTipoId;
    private String descripcion;
    private Integer lectivoId;
    private LocalDateTime created;
    private LocalDateTime updated;

}
