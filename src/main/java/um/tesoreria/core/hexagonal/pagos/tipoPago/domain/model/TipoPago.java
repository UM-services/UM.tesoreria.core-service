package um.tesoreria.core.hexagonal.pagos.tipoPago.domain.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TipoPago {
    private Integer tipoPagoId;

    @Builder.Default
    private String nombre = "";
}
