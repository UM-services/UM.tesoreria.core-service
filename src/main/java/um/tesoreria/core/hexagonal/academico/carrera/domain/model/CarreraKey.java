package um.tesoreria.core.hexagonal.academico.carrera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarreraKey {

    private String unified;
    private Long uniqueId;
    private Integer facultadId;
    private Integer planId;
    private Integer carreraId;
    private String nombre;
    private String iniciales;
    private String titulo;
    private Byte chequeraunica;
}
