package um.tesoreria.core.hexagonal.pagos.pago.domain.model;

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
public class Pago {

    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    private Integer orden;
    private OffsetDateTime fecha;
    private BigDecimal importePagado;
    private Byte reemplazo;
    private Long chequeraPagoId;
    private Long chequeraPagoReemplazoId;
    private Integer tipoPagoId;
}
