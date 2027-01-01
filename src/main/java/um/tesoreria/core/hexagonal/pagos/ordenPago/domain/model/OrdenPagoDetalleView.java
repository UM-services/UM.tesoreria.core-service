package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrdenPagoDetalleView {

    @Builder.Default
    private String id = "";
    @Builder.Default
    private String ordenPagoDetalle = "";

}
