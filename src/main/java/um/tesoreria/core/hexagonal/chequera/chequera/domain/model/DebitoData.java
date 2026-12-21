package um.tesoreria.core.hexagonal.chequera.chequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DebitoData {

    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Long chequeraId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    private Integer debitoTipoId;
    private String cbu;
    private String numeroTarjeta;
    private String observaciones;
    private java.time.OffsetDateTime fechaBaja;

    public String cuotaKey() {
        return facultadId + "." + tipoChequeraId + "." + chequeraSerieId + "." + productoId + "." + alternativaId
                + "." + cuotaId;
    }

}
