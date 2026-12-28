package um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EjercicioCierre {
    private LocalDate fechaInicio;
    private LocalDate fechaFinal;
    private Byte bloqueado;
}
