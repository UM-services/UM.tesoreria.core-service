package um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.persistence.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "reserva_vacante")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservaVacanteEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID reservaVacanteId;

    private Long personaUniqueId;
    private UUID campanhaId;
    private String estado;
    private BigDecimal importe;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime vencimiento;

    /**
     * Claim de la notificación de pago (idempotencia de `payment-processed` en umhub). Columna
     * agregada con {@code docs/sql/V416__reserva_vacante_notificacion_pago.sql}.
     */
    @Builder.Default
    @Column(name = "notificacion_pago", nullable = false)
    private Boolean notificacionPago = false;
}
