package um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PagoManualNuevo(
        Long chequeraCuotaId,
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        Integer productoId,
        Integer alternativaId,
        Integer cuotaId,
        Integer orden,
        Integer mes,
        Integer anho,
        OffsetDateTime fecha,
        BigDecimal importe,
        String observaciones,
        Integer tipoPagoId) {
}
