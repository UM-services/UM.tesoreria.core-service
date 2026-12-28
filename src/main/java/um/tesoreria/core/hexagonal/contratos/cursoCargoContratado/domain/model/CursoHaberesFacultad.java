package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model;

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
public class CursoHaberesFacultad {

    private Integer facultadId;
    @Builder.Default
    private String nombre = "";
    @Builder.Default
    private String codigoempresa = "";
    @Builder.Default
    private String server = "";
    @Builder.Default
    private String dbadm = "";
    @Builder.Default
    private String dsn = "";
    @Builder.Default
    private BigDecimal cuentacontable = BigDecimal.ZERO;
    @Builder.Default
    private String apiserver = "";
    private Integer guaraniResponsableAcademica;
    @Builder.Default
    private Long apiport = 0L;
    private LocalDateTime created;
    private LocalDateTime updated;

}
