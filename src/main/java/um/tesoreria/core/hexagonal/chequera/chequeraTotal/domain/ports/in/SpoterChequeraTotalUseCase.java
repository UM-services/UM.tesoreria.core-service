package um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in;

import java.math.BigDecimal;
import java.util.List;

public interface SpoterChequeraTotalUseCase {
    record TotalData(Integer productoId, BigDecimal total, BigDecimal pagado) {
    }
    void saveAll(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, List<TotalData> items);
}
