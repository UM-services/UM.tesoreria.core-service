package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.text.MessageFormat;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CursoCargoContratadoPersonaResumen {
    private BigDecimal personaId;
    private String apellido;
    private String nombre;
    private String cuit;

    public String getApellidoNombre() {
        return MessageFormat.format("{0}, {1}", apellido, nombre);
    }
}
