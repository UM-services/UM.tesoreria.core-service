package um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TipoChequeraMercadoPagoCreditCard {

    private UUID id;
    private Integer tipoChequeraId;
    private Integer alternativaId;
    private Integer installments;
    private Integer defaultInstallments;
    @Builder.Default
    private Byte active = 1;
    private LocalDateTime created;
    private LocalDateTime updated;
}
