package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CuotaPeriodo {

    private Integer mes;
    private Integer anho;
    private Long cantidad;

}
