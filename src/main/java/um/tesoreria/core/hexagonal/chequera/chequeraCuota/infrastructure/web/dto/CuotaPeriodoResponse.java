package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CuotaPeriodoResponse {

    private Integer mes;
    private Integer anho;
    private Long cantidad;

}
