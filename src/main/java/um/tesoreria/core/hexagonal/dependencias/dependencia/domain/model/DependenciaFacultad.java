package um.tesoreria.core.hexagonal.dependencias.dependencia.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DependenciaFacultad {

    private Integer facultadId;
    private String nombre;
    private String codigoempresa;
    private String server;
    private String dbadm;
    private String dsn;
    private BigDecimal cuentacontable;
    private String apiserver;
    private Long apiport;
    private Integer guaraniResponsableAcademica;
    private LocalDateTime created;
    private LocalDateTime updated;

}
