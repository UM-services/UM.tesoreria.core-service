package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CoeficienteInflacion {

    private Long coeficienteinflacionId;
    private Integer anho;
    private Integer mes;
    private BigDecimal coeficiente;
    private LocalDateTime created;
    private LocalDateTime updated;

    public CoeficienteInflacion(Long coeficienteinflacionId, Integer anho, Integer mes, BigDecimal coeficiente) {
        this.coeficienteinflacionId = coeficienteinflacionId;
        this.anho = anho;
        this.mes = mes;
        this.coeficiente = coeficiente;
    }

}
