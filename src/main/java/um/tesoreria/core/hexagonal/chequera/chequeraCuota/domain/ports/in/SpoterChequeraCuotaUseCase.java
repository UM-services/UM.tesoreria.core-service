package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public interface SpoterChequeraCuotaUseCase {
    record CuotaData(Long chequeraId, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                     Integer productoId, Integer alternativaId, Integer cuotaId, Integer mes, Integer anho,
                     Integer arancelTipoId, OffsetDateTime vencimiento1, BigDecimal importe1,
                     OffsetDateTime vencimiento2, BigDecimal importe2, OffsetDateTime vencimiento3,
                     BigDecimal importe3) {
    }
    void saveAll(List<CuotaData> cuotas);
}
