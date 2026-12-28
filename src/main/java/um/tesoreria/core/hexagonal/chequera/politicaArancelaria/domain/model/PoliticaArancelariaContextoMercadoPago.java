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
public class PoliticaArancelariaContextoMercadoPago {

    private Long mercadoPagoContextId;
    private Long chequeraCuotaId;
    private OffsetDateTime fechaVencimiento;
    private BigDecimal importe;
    private Byte changed;
    private Byte activo;
    private BigDecimal importePagado;
}
