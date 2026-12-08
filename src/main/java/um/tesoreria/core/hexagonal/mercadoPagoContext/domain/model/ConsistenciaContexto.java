package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Resultado de verificar/ajustar la consistencia entre una cuota y su contexto de Mercado Pago.
 *
 * <p>{@code antes} corresponde a lo persistido en {@code mercado_pago_context};
 * {@code despues} al par que debería publicarse (el que devuelve el resolver).</p>
 */
@Getter
@Builder
public class ConsistenciaContexto {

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
