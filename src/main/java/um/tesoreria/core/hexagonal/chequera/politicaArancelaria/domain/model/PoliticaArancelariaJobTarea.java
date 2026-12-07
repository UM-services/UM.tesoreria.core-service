package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Tarea de una corrida masiva: una persona. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoliticaArancelariaJobTarea {

    private Long tareaId;
    private Long jobId;
    private BigDecimal personaId;
    private Integer documentoId;
    private PoliticaArancelariaTareaEstado estado;

    @Builder.Default
    private int cuotasEvaluadas = 0;
    @Builder.Default
    private int cuotasActualizadas = 0;
    @Builder.Default
    private int cuotasOmitidas = 0;
    @Builder.Default
    private int cuotasError = 0;

    private String mensaje;
    private OffsetDateTime finalizado;
}
