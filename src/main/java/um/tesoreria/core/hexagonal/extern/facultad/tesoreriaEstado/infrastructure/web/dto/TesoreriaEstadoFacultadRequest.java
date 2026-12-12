package um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Contrato de escritura contra {@code um.facultad.core-service}.
 * La fecha tope viaja como día calendario ({@code yyyy-MM-dd}).
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TesoreriaEstadoFacultadRequest {

    private BigDecimal deuda;
    private Byte manual;
    private String observaciones;
    private LocalDate fechaTope;
}
