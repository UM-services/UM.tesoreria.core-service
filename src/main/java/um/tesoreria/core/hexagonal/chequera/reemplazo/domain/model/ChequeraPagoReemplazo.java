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
public class ChequeraPagoReemplazo {
    private Long chequeraPagoReemplazoId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    @Builder.Default
    private Integer orden = 0;
    @Builder.Default
    private Integer mes = 0;
    @Builder.Default
    private Integer anho = 0;
    private OffsetDateTime fecha;
    private OffsetDateTime acreditacion;
    @Builder.Default
    private BigDecimal importe = BigDecimal.ZERO;
    @Builder.Default
    private String path = "";
    @Builder.Default
    private String archivo = "";
    @Builder.Default
    private String observaciones = "";
    private Long archivoBancoId;
    private Long archivoBancoIdAcreditacion;
    @Builder.Default
    private Integer verificador = 0;
    private Integer tipoPagoId;
}
