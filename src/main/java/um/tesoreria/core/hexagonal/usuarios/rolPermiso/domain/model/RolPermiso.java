package um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model;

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
public class RolPermiso {
    private Long rolPermisoId;
    private Long rolId;
    private Long permisoId;
    private LocalDateTime created;
    private LocalDateTime updated;
    private RolResumen rol;
    private PermisoResumen permiso;
}
