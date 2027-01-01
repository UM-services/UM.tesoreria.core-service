package um.tesoreria.core.hexagonal.chequera.producto.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductoTipoChequeraResponse {

    private Long lectivototalId;
    private Integer productoId;
    private String nombre;
    private Integer facultadId;
    private Integer lectivoId;
    private Integer tipochequeraId;
    private LocalDateTime created;
    private LocalDateTime updated;

}
