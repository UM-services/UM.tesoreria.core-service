package um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservaVacante {

    public static final String ESTADO_PENDIENTE = "pendiente";
    public static final String ESTADO_PAGADO = "pagado";
    public static final String ESTADO_PREFERENCIA_FALLIDA = "preferencia_fallida";

    private UUID reservaVacanteId;
    private Long personaUniqueId;
    private UUID campanhaId;
    private String estado;
    private BigDecimal importe;
    private OffsetDateTime vencimiento;
    /**
     * Marca de idempotencia de la notificación de pago a n8n: el primero que la reclama (claim
     * atómico con lock pesimista) es el único que notifica. Se libera si el envío falla.
     */
    private Boolean notificacionPago;
    private CampanhaReserva campanha;
    private PersonaReserva persona;
    private DomicilioReserva domicilio;
    private LocalDateTime created;
    private LocalDateTime updated;
}
