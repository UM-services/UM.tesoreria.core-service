package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MercadoPagoReservaVacante {

    private UUID reservaVacanteId;
    private Long personaUniqueId;
    private UUID campanhaId;
    private String estado;
    private BigDecimal importe;
    private OffsetDateTime vencimiento;
    private Boolean notificacionPago;
    private Object campanha;
    private Object persona;
    private Object domicilio;
    private LocalDateTime created;
    private LocalDateTime updated;

}
