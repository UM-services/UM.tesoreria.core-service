package um.tesoreria.core.hexagonal.personas.persona.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Alumno inscripto/preinscripto que todavía no tiene chequera.
 * Incluye el plan/carrera y, para preuniversitario, las observaciones de la preinscripción.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendienteChequera {

    private BigDecimal personaId;
    private Integer documentoId;
    private String apellido;
    private String nombre;
    private String apellidoNombre;

    private Integer planId;
    private String planNombre;
    private Integer carreraId;
    private String carreraNombre;

    private Integer curso;
    private String observaciones;

}
