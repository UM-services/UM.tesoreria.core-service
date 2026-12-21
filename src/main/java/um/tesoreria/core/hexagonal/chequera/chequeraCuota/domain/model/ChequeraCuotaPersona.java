package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraCuotaPersona {
    private Long chequeraCuotaId;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    @Builder.Default
    private Integer mes = 0;
    @Builder.Default
    private Integer anho = 0;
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
    @Builder.Default
    private String codigoBarras = "";
    @Builder.Default
    private String i2Of5 = "";
    @Builder.Default
    private Byte pagado = 0;
    @Builder.Default
    private Byte baja = 0;
    @Builder.Default
    private Byte manual = 0;
    @Builder.Default
    private Integer tramoId = 0;
    private LocalDateTime created;
    private LocalDateTime updated;
}
