package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoliticaArancelariaConsistencia {

    private Long chequeraCuotaId;
    private String cuotaKey;
    private Long mercadoPagoContextId;
    private String preferenceId;
    private String initPoint;
    private boolean consistente;
    private boolean actualizado;
    private boolean dryRun;
    private int contextosActivos;
    private PoliticaArancelariaEstadoConsistencia estado;
    private OffsetDateTime fechaVencimientoAntes;
    private OffsetDateTime fechaVencimientoDespues;
    private BigDecimal importeAntes;
    private BigDecimal importeDespues;
    private String error;
}
