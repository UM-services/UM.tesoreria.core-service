package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoliticaArancelariaLectivoCuota {

    private Long lectivoCuotaId;
    private Integer facultadId;
    private Integer lectivoId;
    private Integer tipoChequeraId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    private Integer mes;
    private Integer anho;
    private OffsetDateTime vencimiento1;
    private BigDecimal importe1;
    private OffsetDateTime vencimiento2;
    private BigDecimal importe2;
    private OffsetDateTime vencimiento3;
    private BigDecimal importe3;
    private Integer tramoId;
}
