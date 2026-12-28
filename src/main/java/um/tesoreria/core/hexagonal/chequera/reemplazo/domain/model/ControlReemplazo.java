package um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ControlReemplazo {

    private Long chequeraSerieControlId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Byte reemplazada;
    private Integer facultadIdNueva;
    private Integer tipoChequeraIdNueva;
    private Long chequeraSerieIdNueva;
    private Byte eliminada;
}
