package um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.web.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ArancelTipoRequest {
    private Integer arancelTipoId;
    private String descripcion;
    private Byte medioArancel;
    private Integer arancelTipoIdCompleto;
    private Byte habilitado;
    private LocalDateTime created;
    private LocalDateTime updated;
}
