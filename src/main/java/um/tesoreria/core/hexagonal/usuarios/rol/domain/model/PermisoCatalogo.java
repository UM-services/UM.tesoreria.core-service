package um.tesoreria.core.hexagonal.usuarios.rol.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermisoCatalogo {
    private Long permisoId;
    private String aplicacion;
    private String clave;
}
