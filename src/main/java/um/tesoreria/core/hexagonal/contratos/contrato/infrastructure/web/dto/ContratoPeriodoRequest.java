package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContratoPeriodoRequest {
    private Long contratoId;
    @Builder.Default
    private Integer anho = 0;
    @Builder.Default
    private Integer mes = 0;
    private Long contratoFacturaId;
    private Long contratoChequeId;
    @Builder.Default
    private BigDecimal importe = BigDecimal.ZERO;
    private Byte marcaTemporal;
}
