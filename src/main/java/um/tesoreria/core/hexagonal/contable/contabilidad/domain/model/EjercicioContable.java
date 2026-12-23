package um.tesoreria.core.hexagonal.contable.contabilidad.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EjercicioContable {

    private Integer ejercicioId;
    private LocalDate fechaInicio;
    private LocalDate fechaFinal;
    private Byte bloqueado;

}
