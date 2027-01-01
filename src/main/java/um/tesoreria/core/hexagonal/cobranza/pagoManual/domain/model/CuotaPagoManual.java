package um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model;

import java.math.BigDecimal;

public record CuotaPagoManual(
        Long chequeraCuotaId,
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        Integer productoId,
        Integer alternativaId,
        Integer cuotaId,
        Integer mes,
        Integer anho,
        BigDecimal importe1,
        Byte baja) {
}
