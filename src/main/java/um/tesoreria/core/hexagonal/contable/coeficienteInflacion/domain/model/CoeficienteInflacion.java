package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Coeficiente del ajuste por inflación de un mes: uno por año y mes. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CoeficienteInflacion {

    private Long coeficienteinflacionId;
    private Integer anho;
    private Integer mes;
    private BigDecimal coeficiente;
}