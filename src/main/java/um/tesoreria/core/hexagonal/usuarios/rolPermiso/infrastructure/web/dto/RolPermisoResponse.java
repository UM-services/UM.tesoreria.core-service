package um.tesoreria.core.hexagonal.usuarios.rolPermiso.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RolPermisoResponse {
    private Long rolPermisoId;
    private Long rolId;
    private Long permisoId;
    private LocalDateTime created;
    private LocalDateTime updated;
    private RolResumenResponse rol;
    private PermisoResumenResponse permiso;
}
