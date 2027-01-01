package um.tesoreria.core.hexagonal.contratos.contrato.domain.model;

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
public class ContratoFactura {
    private Long contratofacturaId;
    private Long contratoId;
    private Integer comprobanteId;
    @Builder.Default
    private Integer prefijo = 0;
    private Long numerocomprobante;
    private OffsetDateTime fecha;
    @Builder.Default
    private BigDecimal importe = BigDecimal.ZERO;
    @Builder.Default
    private Byte pendiente = 0;
    @Builder.Default
    private Byte excluido = 0;
    private OffsetDateTime acreditacion;
    @Builder.Default
    private Integer envio = 0;
    @Builder.Default
    private String cbu = "";
    private LocalDateTime created;
    private LocalDateTime updated;
}
