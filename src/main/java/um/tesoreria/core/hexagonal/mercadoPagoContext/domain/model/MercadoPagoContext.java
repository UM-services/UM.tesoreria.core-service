package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MercadoPagoContext {

    private Long mercadoPagoContextId;
    private Long chequeraCuotaId;
    private UUID reservaVacanteId;
    private String initPoint;
    private OffsetDateTime fechaVencimiento;

    @Builder.Default
    private BigDecimal importe = BigDecimal.ZERO;

    @Builder.Default
    private Byte changed = 0;

    private OffsetDateTime lastVencimientoUpdated;
    private String preferenceId;
    private String preference;

    @Builder.Default
    private Byte activo = 0;

    private Long chequeraPagoId;
    private String idMercadoPago;
    private String status;
    private OffsetDateTime fechaPago;
    private OffsetDateTime fechaAcreditacion;

    /**
     * {@code date_last_updated} del pago en Mercado Pago (columna {@code date_last_updated}, V417).
     * Permite descartar eventos entregados fuera de orden: un webhook viejo no pisa el estado de un
     * pago más nuevo del mismo contexto.
     */
    private OffsetDateTime dateLastUpdated;

    @Builder.Default
    private BigDecimal importePagado = BigDecimal.ZERO;

    private String payment;

    private MercadoPagoChequeraCuota chequeraCuota;
    private MercadoPagoReservaVacante reservaVacante;
}
