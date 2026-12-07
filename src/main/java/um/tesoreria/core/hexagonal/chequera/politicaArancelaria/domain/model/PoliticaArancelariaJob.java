package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Corrida masiva de P.A. sobre deuda vencida. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoliticaArancelariaJob {

    private Long jobId;
    private Integer lectivoId;
    private Integer facultadId;
    private Integer geograficaId;
    private PoliticaArancelariaJobEstado estado;
    private boolean dryRun;
    private int plazoDias;
    private String alcanceImportes;
    private boolean usarReferencia;
    private boolean marcarManual;

    private int totalTareas;
    private int tareasOk;
    private int tareasOmitidas;
    private int tareasError;
    private int tareasPendientes;

    private int cuotasEvaluadas;
    private int cuotasActualizadas;
    private int cuotasOmitidas;
    private int cuotasError;
    private BigDecimal importe3Incremento;

    private Long usuarioId;
    private String usuarioLogin;
    private OffsetDateTime heartbeat;
    private OffsetDateTime iniciado;
    private OffsetDateTime finalizado;
    private String mensaje;
    private BigDecimal ultimaPersonaId;
}
