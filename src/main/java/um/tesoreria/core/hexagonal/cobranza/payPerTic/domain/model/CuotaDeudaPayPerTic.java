package um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model;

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
public class CuotaDeudaPayPerTic {

    private Long chequeraCuotaId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    private Integer mes;
    private Integer anho;
    private OffsetDateTime vencimiento1;
    @Builder.Default
    private BigDecimal importe1 = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal importe1Original = BigDecimal.ZERO;
    private OffsetDateTime vencimiento2;
    @Builder.Default
    private BigDecimal importe2 = BigDecimal.ZERO;
    private BigDecimal importe2Original;
    private OffsetDateTime vencimiento3;
    @Builder.Default
    private BigDecimal importe3 = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal importe3Original = BigDecimal.ZERO;
    private String codigoBarras;
    private String i2Of5;
    private Byte pagado;
    private Byte baja;
    private Byte manual;
    private Integer tramoId;

    public String getKey() {
        String string = String.format("%02d", facultadId);
        string += String.format("%03d", tipoChequeraId);
        string += String.format("%05d", chequeraSerieId);
        string += productoId;
        string += String.format("%02d", alternativaId);
        string += String.format("%03d", cuotaId);
        return string;
    }

}
