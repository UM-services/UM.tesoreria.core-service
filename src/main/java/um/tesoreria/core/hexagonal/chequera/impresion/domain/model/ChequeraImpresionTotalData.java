package um.tesoreria.core.hexagonal.chequera.impresion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraImpresionTotalData {

    private Integer productoId;
    private BigDecimal total;

}
