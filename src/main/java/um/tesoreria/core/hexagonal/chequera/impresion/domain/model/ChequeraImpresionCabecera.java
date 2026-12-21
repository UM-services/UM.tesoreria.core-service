package um.tesoreria.core.hexagonal.chequera.impresion.domain.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraImpresionCabecera {
    private Long chequeraImpresionCabeceraId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private OffsetDateTime fecha;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
    private Integer geograficaId;
    private Integer arancelTipoId;
    private Integer alternativaId;
    private String usuarioId;
    private Long version;

    @Builder.Default
    private byte hpum = 0;

    @Builder.Default
    private BigDecimal becaPorcentaje = BigDecimal.ZERO;
    private String becaResolucion;
    private OffsetDateTime becaFecha;
    private Long becaUserId;
}
