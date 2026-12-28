package um.tesoreria.core.hexagonal.contable.lectivoTotal.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LectivoTotalResponse(Long lectivoTotalId, Integer facultadId, Integer lectivoId,
                                   Integer tipoChequeraId, Integer productoId, BigDecimal total,
                                   LocalDateTime created, LocalDateTime updated) {
}
