package um.tesoreria.core.hexagonal.personas.persona.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonaVencimiento {

    private Long chequeraCuotaId;
    private Long mercadoPagoContextId;
    private String producto;
    private String periodo;
    private String vencimiento;
    private BigDecimal importe;
    private String initPoint;

}
