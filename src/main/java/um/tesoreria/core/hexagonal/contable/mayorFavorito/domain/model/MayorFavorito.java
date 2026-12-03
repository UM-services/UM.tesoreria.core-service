package um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** Grupo de cuentas con nombre que un usuario guarda para volver a elegirlo en el Mayor. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MayorFavorito {

    /** Largo máximo del nombre (columna {@code nombre} de {@code mayor_favorito}). */
    public static final int NOMBRE_MAXIMO = 80;

    private Long favoritoId;
    private Long usuarioId;
    private String nombre;
    /** Números de cuenta (11 dígitos) en el orden en que se eligieron. */
    private List<Long> cuentas;
}