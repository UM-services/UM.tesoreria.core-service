package um.tesoreria.core.hexagonal.dependencias.facultad.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacultadPersona {

    private Long chequeraId;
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

    @Builder.Default
    private Long apiport = 0L;

    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
}
