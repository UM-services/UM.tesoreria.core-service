package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReemplazoChequeraRequest {

    @NotNull
    private Integer facultadId;
    @NotNull
    private Integer tipoChequeraId;
    @NotNull
    private Long chequeraSerieId;

    @NotNull
    private Integer facultadIdNueva;
    @NotNull
    private Integer tipoChequeraIdNueva;
    @NotNull
    private Long chequeraSerieIdNueva;

}
