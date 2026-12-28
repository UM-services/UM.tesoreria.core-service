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
public class ChequeraSerieReemplazo {
    private Long chequeraReemplazoId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
    private Long arancelTipoId;
    private Integer cursoId;
    @Builder.Default
    private int asentado = 0;
    @Builder.Default
    private Integer geograficaId = 1;
    @Builder.Default
    private OffsetDateTime fecha = OffsetDateTime.now();
    @Builder.Default
    private int cuotasPagadas = 0;
    @Builder.Default
    private String observaciones = "";
    @Builder.Default
    private Integer alternativaId = 1;
    @Builder.Default
    private byte algoPagado = 0;
    private Integer tipoImpresionId;
    private String usuarioId;
}
