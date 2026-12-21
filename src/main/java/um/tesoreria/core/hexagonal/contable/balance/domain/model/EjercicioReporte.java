package um.tesoreria.core.hexagonal.contable.balance.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EjercicioReporte {

    private Integer ejercicioId;
    private String nombre;
    private LocalDate fechaInicio;
    private LocalDate fechaFinal;
    private Byte bloqueado;

}
