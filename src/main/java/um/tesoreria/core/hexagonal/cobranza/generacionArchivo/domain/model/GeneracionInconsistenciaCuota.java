package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record GeneracionInconsistenciaCuota(
        Long chequeraCuotaId,
        Long chequeraId,
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        Integer productoId,
        Integer alternativaId,
        Integer cuotaId,
        Integer mes,
        Integer anho,
        OffsetDateTime vencimiento1,
        OffsetDateTime vencimiento2,
        OffsetDateTime vencimiento3,
        BigDecimal importe1,
        BigDecimal importe2,
        BigDecimal importe3,
        BigDecimal importe1Original,
        BigDecimal importe2Original,
        BigDecimal importe3Original,
        String codigoBarras) {
}
