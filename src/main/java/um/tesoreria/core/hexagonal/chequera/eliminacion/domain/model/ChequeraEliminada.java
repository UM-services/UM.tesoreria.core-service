package um.tesoreria.core.hexagonal.chequera.eliminacion.domain.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraEliminada {

    private Long chequeraEliminadaId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
    private Integer arancelTipoId;
    private Integer cursoId;
    @Builder.Default
    private byte asentado = 0;
    private Integer geograficaId;
    private OffsetDateTime fecha;
    @Builder.Default
    private int cuotasPagadas = 0;
    @Builder.Default
    private String observaciones = "";
    private Integer alternativaId;
    @Builder.Default
    private byte algoPagado = 0;
    private Integer tipoImpresionId;
    private String usuarioId;

}
