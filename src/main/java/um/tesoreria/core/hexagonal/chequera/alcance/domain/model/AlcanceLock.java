package um.tesoreria.core.hexagonal.chequera.alcance.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/** Bloqueo vigente de un alcance y el trabajo que lo posee. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlcanceLock {

    public static final String TIPO_GENERACION = "GENERACION";
    public static final String TIPO_ENVIO = "ENVIO";
    public static final String TIPO_PROCESO = "PROCESO";

    private Long lockId;
    private Integer lectivoId;
    private Integer facultadId;
    private Integer geograficaId;
    private String tipo;
    private Long refId;
    private String usuarioLogin;
    private OffsetDateTime created;

    public AlcanceChequera alcance() {
        return new AlcanceChequera(lectivoId, facultadId, geograficaId);
    }
}
