package um.tesoreria.core.hexagonal.dependencias.dependencia.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DependenciaGeografica {

    private Integer geograficaId;
    private String nombre;
    private Byte sinChequera;

}
