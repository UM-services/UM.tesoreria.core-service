package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraPagoAsiento {

    private Long chequeraPagoAsientoId;
    private Long chequeraPagoId;
    private Long chequeraPagoReemplazoId;
    private Integer tipoPagoId;
    private OffsetDateTime fecha;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    private Integer orden;
    private Integer item;
    private BigDecimal cuenta;
    @Builder.Default
    private byte debita = 0;
    @Builder.Default
    private BigDecimal importe = BigDecimal.ZERO;
    private LocalDateTime created;
    private LocalDateTime updated;

}
