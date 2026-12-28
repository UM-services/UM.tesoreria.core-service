package um.tesoreria.core.hexagonal.umhub.consulta.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultaDomicilioDatos {

    private Integer facultadId;
    private String calle;
    private String puerta;
    private String piso;
    private String dpto;
    private String codigoPostal;
    private Integer provinciaId;
    private Integer localidadId;
    private String telefono;
    private String movil;
    private String emailPersonal;
    private String emailInstitucional;

}
