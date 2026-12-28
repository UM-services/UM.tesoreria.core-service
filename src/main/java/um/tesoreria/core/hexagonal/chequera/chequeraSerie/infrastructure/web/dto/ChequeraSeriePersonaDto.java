package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraSeriePersonaDto {
    private BigDecimal personaId;
    private Integer documentoId;
    @Builder.Default
    private String apellido = "";
    @Builder.Default
    private String nombre = "";
}
