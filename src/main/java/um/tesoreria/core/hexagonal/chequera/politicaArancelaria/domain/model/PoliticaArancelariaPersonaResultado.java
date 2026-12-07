package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Resultado agregado de procesar una persona. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoliticaArancelariaPersonaResultado {

    private BigDecimal personaId;
    private Integer documentoId;
    private boolean dryRun;

    @Builder.Default
    private int cuotasEvaluadas = 0;
    @Builder.Default
    private int cuotasActualizadas = 0;
    @Builder.Default
    private int cuotasOmitidas = 0;
    @Builder.Default
    private int cuotasError = 0;
    @Builder.Default
    private int seriesOmitidas = 0;
    @Builder.Default
    private BigDecimal importe3Incremento = BigDecimal.ZERO;

    @Builder.Default
    private List<PoliticaArancelariaResultado> detalles = new ArrayList<>();
}
