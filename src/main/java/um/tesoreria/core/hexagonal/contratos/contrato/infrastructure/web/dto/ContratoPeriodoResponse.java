package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto;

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
public class ContratoPeriodoResponse {
    private Long contratoPeriodoId;
    private Long contratoId;
    private Integer anho;
    private Integer mes;
    private Long contratoFacturaId;
    private Long contratoChequeId;
    private BigDecimal importe;
    private Byte marcaTemporal;
    private ContratoResponse contrato;
    private LocalDateTime created;
    private LocalDateTime updated;
}
