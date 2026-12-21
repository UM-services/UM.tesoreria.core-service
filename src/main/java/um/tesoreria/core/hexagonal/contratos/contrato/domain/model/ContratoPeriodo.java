package um.tesoreria.core.hexagonal.contratos.contrato.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContratoPeriodo {
    private Long contratoPeriodoId;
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
    private Contrato contrato;
    private LocalDateTime created;
    private LocalDateTime updated;

    public String periodoKey() {
        return this.anho + "." + this.mes;
    }
}
