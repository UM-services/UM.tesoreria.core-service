package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraPagoTipoPago {
    private Integer tipoPagoId;

    @Builder.Default
    private String nombre = "";
}
