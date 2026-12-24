package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record CuotaChequeraInput(Long chequeraId, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                 Integer productoId, Integer alternativaId, Integer cuotaId, Integer mes, Integer anho,
                                 Integer arancelTipoId, OffsetDateTime vencimiento1, BigDecimal importe1,
                                 BigDecimal importe1Original, OffsetDateTime vencimiento2, BigDecimal importe2,
                                 BigDecimal importe2Original, OffsetDateTime vencimiento3, BigDecimal importe3,
                                 BigDecimal importe3Original, String codigoBarras, String i2Of5, Byte pagado,
                                 Byte baja, Byte manual, Byte compensada, Integer tramoId) {
}
