package um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeudorChequeraResponse {

    private BigDecimal personaId;
    private Integer documentoId;
    private String apellido;
    private String nombre;
    private String apellidoNombre;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Long chequeraId;
    private Integer lectivoId;
    private Integer geograficaId;
    private Integer cuotasDeuda;
    private BigDecimal importeDeuda;

}
