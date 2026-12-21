package um.tesoreria.core.hexagonal.dependencias.localidad.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocalidadResponse {

    private Long uniqueId;
    private Integer facultadId;
    private Integer provinciaId;
    private Integer localidadId;
    private String nombre;
}
