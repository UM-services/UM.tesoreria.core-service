package um.tesoreria.core.hexagonal.chequera.chequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DomicilioData {

    private Long domicilioId;
    private BigDecimal personaId;
    private Integer documentoId;
    private String emailPersonal;
    private String emailInstitucional;

}
