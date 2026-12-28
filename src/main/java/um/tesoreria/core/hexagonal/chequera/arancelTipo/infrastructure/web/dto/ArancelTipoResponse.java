package um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.web.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelTipoResponse {
    private Integer arancelTipoId;
    private String descripcion;
    private Byte medioArancel;
    private Integer arancelTipoIdCompleto;
    private Byte habilitado;
    private LocalDateTime created;
    private LocalDateTime updated;
}
