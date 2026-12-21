package um.tesoreria.core.hexagonal.chequera.impresion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraImpresionAlternativaData {

    private Integer productoId;
    private String titulo;
    private Integer cuotas;

}
