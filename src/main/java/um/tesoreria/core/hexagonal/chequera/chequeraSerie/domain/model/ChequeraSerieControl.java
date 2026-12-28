package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraSerieControl {

    private Long chequeraSerieControlId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    @Builder.Default
    private Byte reemplazada = 0;
    private Integer facultadIdNueva;
    private Integer tipoChequeraIdNueva;
    private Long chequeraSerieIdNueva;
    @Builder.Default
    private Byte eliminada = 0;

}
