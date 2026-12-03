package um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Una cuota tal como quedó en el snapshot de impresión. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditoriaCuota {

    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    private String titulo;
    private Integer mes;
    private Integer anio;
    private Integer cuotas;
    private BigDecimal total;
    private OffsetDateTime vencimiento1;
    private BigDecimal importe1;
    private OffsetDateTime vencimiento2;
    private BigDecimal importe2;
    private OffsetDateTime vencimiento3;
    private BigDecimal importe3;

}
