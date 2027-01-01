package um.tesoreria.core.hexagonal.sistema.tipoImpresion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TipoImpresion {

    private Integer tipoImpresionId;
    private String nombre;

}
