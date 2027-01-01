package um.tesoreria.core.hexagonal.dependencias.provincia.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProvinciaResponse {

    private Long uniqueId;
    private Integer facultadId;
    private Integer provinciaId;
    private String nombre;
    private Integer codigosantander;
}
