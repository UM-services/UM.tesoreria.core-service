package um.tesoreria.core.hexagonal.chequera.spoter.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record SpoterCuotaData(Long chequeraId, Integer facultadId, Integer tipoChequeraId,
                              Long chequeraSerieId, Integer productoId, Integer alternativaId,
                              Integer cuotaId, Integer mes, Integer anho, Integer arancelTipoId,
                              OffsetDateTime vencimiento1, BigDecimal importe1, OffsetDateTime vencimiento2,
                              BigDecimal importe2, OffsetDateTime vencimiento3, BigDecimal importe3) {
}
