package um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.model;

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
public class LectivoTotal {

    private Long lectivoTotalId;
    private Integer facultadId;
    private Integer lectivoId;
    private Integer tipoChequeraId;
    private Integer productoId;
    @Builder.Default
    private BigDecimal total = BigDecimal.ZERO;
    private LocalDateTime created;
    private LocalDateTime updated;

    public LectivoTotal(Long lectivoTotalId, Integer facultadId, Integer lectivoId, Integer tipoChequeraId,
                        Integer productoId, BigDecimal total) {
        this.lectivoTotalId = lectivoTotalId;
        this.facultadId = facultadId;
        this.lectivoId = lectivoId;
        this.tipoChequeraId = tipoChequeraId;
        this.productoId = productoId;
        this.total = total;
    }

}
