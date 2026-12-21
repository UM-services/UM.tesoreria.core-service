package um.tesoreria.core.hexagonal.dependencias.provincia.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Provincia {

    private Long uniqueId;
    private Integer facultadId;
    private Integer provinciaId;

    @Builder.Default
    private String nombre = "";

    private Integer codigosantander;
}
