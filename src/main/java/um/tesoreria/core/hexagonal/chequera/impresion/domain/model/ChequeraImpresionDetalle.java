package um.tesoreria.core.hexagonal.chequera.impresion.domain.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraImpresionDetalle {
    private Long chequeraImpresionDetalleId;
    private Long chequeraImpresionCabeceraId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;

    @Builder.Default
    private String titulo = "";

    @Builder.Default
    private BigDecimal total = BigDecimal.ZERO;

    @Builder.Default
    private int cuotas = 0;

    @Builder.Default
    private int mes = 0;

    @Builder.Default
    private int anho = 0;
    private Integer arancelTipoId;
    private OffsetDateTime vencimiento1;

    @Builder.Default
    private BigDecimal importe1 = BigDecimal.ZERO;
    private OffsetDateTime vencimiento2;

    @Builder.Default
    private BigDecimal importe2 = BigDecimal.ZERO;
    private OffsetDateTime vencimiento3;

    @Builder.Default
    private BigDecimal importe3 = BigDecimal.ZERO;
    private String usuarioId;
    private Long version;
}
