package um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UbicacionArticuloUbicacion {
    private Integer ubicacionId;
    private String nombre;
    private Integer dependenciaId;
    private Integer geograficaId;
}
