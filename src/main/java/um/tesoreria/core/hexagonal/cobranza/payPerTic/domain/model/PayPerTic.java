package um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model;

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
public class PayPerTic {

    private String payperticId;
    private String externaltransactionId;
    private String conceptId;
    private String conceptdescription;
    private String payername;
    private String payeremail;
    private String payernumberId;
    private OffsetDateTime uploaddate;
    private OffsetDateTime duedate;
    private OffsetDateTime paymentdate;
    private OffsetDateTime accreditationdate;
    @Builder.Default
    private BigDecimal amount = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal arancelrecaudacion = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal ivaservicio = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal costomediopago = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal costofinanciacion = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal otroscostos = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal impuestosrefacturacion = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal totalfactura = BigDecimal.ZERO;
    private String sheet;
    @Builder.Default
    private Byte importado = 0;
    private LocalDateTime created;
    private LocalDateTime updated;

}
