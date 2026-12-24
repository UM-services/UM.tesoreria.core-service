package um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EjercicioApertura {
    private LocalDate fechaInicio;
    private LocalDate fechaFinal;
    private Byte bloqueado;
    private String nombre;
}
