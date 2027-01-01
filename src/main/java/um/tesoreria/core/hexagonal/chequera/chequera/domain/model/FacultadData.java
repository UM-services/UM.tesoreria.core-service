package um.tesoreria.core.hexagonal.chequera.chequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacultadData {

    private Integer facultadId;
    private String nombre;
    private String apiserver;
    private Long apiport;

}
