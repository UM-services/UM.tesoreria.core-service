package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraPagoProducto {
    private Integer productoId;
    private String nombre;
}
