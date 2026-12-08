package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/** Resultado del endpoint manual por documento. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoliticaArancelariaPersonaResponse {

    private BigDecimal personaId;
    private Integer documentoId;
    private boolean dryRun;
    private int cuotasEvaluadas;
    private int cuotasActualizadas;
    private int cuotasOmitidas;
    private int cuotasError;
    private int seriesOmitidas;
    private BigDecimal importe3Incremento;
    private List<PoliticaArancelariaDetalleResponse> detalles;

    private int preferenciasVerificadas;
    private int preferenciasActualizadas;
    private int preferenciasConsistentes;
    private int preferenciasOmitidas;
    private int preferenciasError;
    private List<PoliticaArancelariaPreferenciaResponse> preferencias;
}
