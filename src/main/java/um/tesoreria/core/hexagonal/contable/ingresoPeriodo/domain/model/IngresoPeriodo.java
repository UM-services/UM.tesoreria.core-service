package um.tesoreria.core.hexagonal.contable.ingresoPeriodo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IngresoPeriodo {
    private Integer facultadId;
    private Integer geograficaId;
    private Integer tipopagoId;
    private Integer mes;
    private Integer anho;
    private Integer cantidad;
    private BigDecimal total;
}
