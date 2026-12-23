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
public class FacultadLectivoSede {

    private Integer lectivoId;
    private Integer geograficaId;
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
}
