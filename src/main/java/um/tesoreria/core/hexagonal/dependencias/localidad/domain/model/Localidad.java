package um.tesoreria.core.hexagonal.dependencias.localidad.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Localidad {

    private Long uniqueId;
    private Integer facultadId;
    private Integer provinciaId;
    private Integer localidadId;

    @Builder.Default
    private String nombre = "";
}
