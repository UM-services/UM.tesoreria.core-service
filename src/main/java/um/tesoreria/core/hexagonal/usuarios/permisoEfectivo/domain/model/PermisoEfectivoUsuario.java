package um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model;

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
public class PermisoEfectivoUsuario {
    private Long userId;
    private Byte administrador;
    private Byte imprimeChequera;
    private Byte numeroOpManual;
    private Byte habilitaOpEliminacion;
    private Byte eliminaChequera;
    private Byte modificaChequera;
}
