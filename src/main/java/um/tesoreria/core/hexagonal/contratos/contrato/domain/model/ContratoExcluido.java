package um.tesoreria.core.hexagonal.contratos.contrato.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContratoExcluido {
    private String personakey;
    private BigDecimal personaId;
    private Integer documentoId;
    private String apellidonombre;
    private BigDecimal total;
}
