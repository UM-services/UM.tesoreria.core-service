package um.tesoreria.core.hexagonal.chequera.chequera.domain.model;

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
public class MercadoPagoContextData {

    private Long mercadoPagoContextId;
    private Long chequeraCuotaId;
    private String initPoint;
    private OffsetDateTime fechaVencimiento;
    private BigDecimal importe;
    private String preferenceId;
    private String preference;
    private Byte activo;
    private String status;

}
