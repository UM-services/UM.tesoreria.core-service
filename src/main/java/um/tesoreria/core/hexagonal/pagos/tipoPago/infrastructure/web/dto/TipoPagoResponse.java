package um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.web.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TipoPagoResponse {
    private Integer tipoPagoId;
    private String nombre;
}
