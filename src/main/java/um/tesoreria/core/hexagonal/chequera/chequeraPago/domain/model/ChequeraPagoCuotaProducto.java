package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraPagoCuotaProducto {

    private Integer productoId;
    private String nombre;
}
