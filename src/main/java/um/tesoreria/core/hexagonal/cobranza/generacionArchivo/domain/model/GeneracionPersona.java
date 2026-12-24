package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeneracionPersona {
    private BigDecimal personaId;
    private Integer documentoId;
    private String apellido;
    private String nombre;
    private String cuit;
    private String sexo;
}
