package um.tesoreria.core.hexagonal.chequera.pagarFile.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PagarFileDeuda(
        Integer alternativaId,
        Integer productoId,
        Integer cuotaId,
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        OffsetDateTime vencimiento1,
        BigDecimal importe1,
        OffsetDateTime vencimiento2,
        BigDecimal importe2,
        OffsetDateTime vencimiento3,
        BigDecimal importe3) {
}
