package um.tesoreria.core.hexagonal.chequera.producto.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Producto {
    private Integer productoId;
    private String nombre;
}
