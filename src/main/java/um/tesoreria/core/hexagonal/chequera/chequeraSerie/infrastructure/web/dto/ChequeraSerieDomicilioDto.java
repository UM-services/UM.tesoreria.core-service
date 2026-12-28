package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraSerieDomicilioDto {
    @Builder.Default
    private String emailPersonal = "";
    @Builder.Default
    private String emailInstitucional = "";
}
