package um.tesoreria.core.hexagonal.umhub.consulta.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultaDeudaTipo {

    private Integer cuotas;
    private BigDecimal deuda;
    private List<ConsultaDeudaChequera> deudas;
    private List<ConsultaVencimiento> vencimientos;

}
