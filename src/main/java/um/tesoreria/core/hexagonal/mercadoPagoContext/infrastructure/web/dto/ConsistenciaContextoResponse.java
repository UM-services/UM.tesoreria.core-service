package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.dto;

import lombok.Builder;
import lombok.Getter;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.EstadoConsistencia;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Resultado de verificar la consistencia de una cuota con su contexto de Mercado Pago. */
@Getter
@Builder
public class ConsistenciaContextoResponse {

    private final Long chequeraCuotaId;
    private final String cuotaKey;
    private final Long mercadoPagoContextId;
    private final String preferenceId;
    private final String initPoint;
    private final boolean consistente;
    private final boolean actualizado;
    private final boolean dryRun;
    private final int contextosActivos;
    private final EstadoConsistencia estado;
    private final OffsetDateTime fechaVencimientoAntes;
    private final OffsetDateTime fechaVencimientoDespues;
    private final BigDecimal importeAntes;
    private final BigDecimal importeDespues;
    private final String error;

}
