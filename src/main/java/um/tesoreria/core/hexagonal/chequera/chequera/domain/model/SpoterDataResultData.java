package um.tesoreria.core.hexagonal.chequera.chequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpoterDataResultData {

    private Boolean status;
    private String message;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private ChequeraSerieDetalleData chequeraSerie;

}
