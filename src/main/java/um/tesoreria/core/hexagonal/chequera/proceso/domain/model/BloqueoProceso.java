package um.tesoreria.core.hexagonal.chequera.proceso.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BloqueoProceso {

    private Integer lectivoId;
    private Integer facultadId;
    private Integer geograficaId;
    private String tipo;
    private Long refId;
    private String usuarioLogin;
}
