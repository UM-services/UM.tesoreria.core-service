package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UMPreferenceMPDto {

    private MercadoPagoContext mercadoPagoContext;
    private Object chequeraCuota;
    private Object reservaVacante;
    private OffsetDateTime fechaVencimientoDestino;
    private BigDecimal importeDestino;
}
