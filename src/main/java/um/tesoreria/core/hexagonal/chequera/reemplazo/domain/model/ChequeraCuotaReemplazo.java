package um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model;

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
public class ChequeraCuotaReemplazo {
    private Long chequeraCuotaReemplazoId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    @Builder.Default
    private int mes = 0;
    @Builder.Default
    private int anho = 0;
    private Integer arancelTipoId;
    private OffsetDateTime vencimiento1;
    @Builder.Default
    private BigDecimal importe1 = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal importe1Original = BigDecimal.ZERO;
    private OffsetDateTime vencimiento2;
    @Builder.Default
    private BigDecimal importe2 = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal importe2Original = BigDecimal.ZERO;
    private OffsetDateTime vencimiento3;
    @Builder.Default
    private BigDecimal importe3 = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal importe3Original = BigDecimal.ZERO;
    @Builder.Default
    private String codigoBarras = "";
    @Builder.Default
    private String i2Of5 = "";
    @Builder.Default
    private byte pagado = 0;
    @Builder.Default
    private byte baja = 0;
    @Builder.Default
    private byte manual = 0;
    private Integer tramoId;
    @Builder.Default
    private byte compensada = 0;
}
