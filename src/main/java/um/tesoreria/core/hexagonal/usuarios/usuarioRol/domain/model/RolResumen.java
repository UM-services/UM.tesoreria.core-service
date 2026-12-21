package um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.model;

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
public class RolResumen {
    private Long rolId;
    private String nombre;
    private String descripcion;
    private String aplicacion;
    private Byte activo;
    private LocalDateTime created;
    private LocalDateTime updated;
}
