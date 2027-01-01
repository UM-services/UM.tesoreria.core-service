package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model;

import java.math.BigDecimal;

public record TotalChequeraInput(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                 Integer productoId, BigDecimal total, BigDecimal pagado) {
}
