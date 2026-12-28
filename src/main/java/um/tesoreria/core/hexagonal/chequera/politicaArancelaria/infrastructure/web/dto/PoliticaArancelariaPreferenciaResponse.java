package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaEstadoConsistencia;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Resultado de la verificación/actualización de la preferencia de una cuota afectada por la P.A. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoliticaArancelariaPreferenciaResponse {

    private Long chequeraCuotaId;
    private String cuotaKey;
    private PoliticaArancelariaEstadoConsistencia estado;
    private String preferenceId;
    private String initPoint;
    private BigDecimal importeAntes;
    private BigDecimal importeDespues;
    private OffsetDateTime fechaVencimientoAntes;
    private OffsetDateTime fechaVencimientoDespues;
    private String error;

}
