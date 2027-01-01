package um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FacultadDto {

    private Integer facultadId = 0;
    private String nombre = "";

}
