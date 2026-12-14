package um.tesoreria.core.hexagonal.chequera.arancelCalculo.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalcularArancelRequest {

    @NotNull
    private Integer facultadId;

    @NotNull
    private Integer tipoChequeraId;

    @NotNull
    private Long chequeraSerieId;
}
