package um.tesoreria.core.hexagonal.personas.persona.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Deudor de chequera con el detalle de cuotas vencidas al día de la consulta.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeudorChequera {

    private BigDecimal personaId;
    private Integer documentoId;
    private String apellido;
    private String nombre;
    private String apellidoNombre;

    @JsonIgnore
    private String personaKey;

    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Long chequeraId;
    private Integer lectivoId;
    private Integer geograficaId;

    private Integer cuotasDeuda;
    private BigDecimal importeDeuda;

}
