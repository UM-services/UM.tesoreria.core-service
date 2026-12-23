package um.tesoreria.core.hexagonal.chequera.producto.domain.model;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductoTipoChequera {

    private Long lectivototalId;
    private Integer productoId;
    private String nombre;
    private Integer facultadId;
    private Integer lectivoId;
    private Integer tipochequeraId;
    private LocalDateTime created;
    private LocalDateTime updated;

}
