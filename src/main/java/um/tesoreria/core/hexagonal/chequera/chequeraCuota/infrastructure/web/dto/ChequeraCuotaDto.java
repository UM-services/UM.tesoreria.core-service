package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraCuotaDto {

    private long chequeraCuotaId = 0;
    private int cuotaId = 0;
    private int mes = 0;
    private int anho = 0;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime vencimiento1;

    private BigDecimal importe1 = BigDecimal.ZERO;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime vencimiento2;

    private BigDecimal importe2 = BigDecimal.ZERO;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime vencimiento3;

    private BigDecimal importe3 = BigDecimal.ZERO;
    private byte pagado = 0;
    private Object producto;
    private Object chequeraPagos = List.of();
    private Object mercadoPagoContext;

}
