package um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Datos mínimos de una cuota de chequera que necesita la importación de rendiciones.
 */
public record CuotaImportacion(
        Long chequeraCuotaId,
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        Integer productoId,
        Integer alternativaId,
        Integer cuotaId,
        Integer mes,
        Integer anho,
        OffsetDateTime vencimiento1,
        BigDecimal importe1,
        BigDecimal importe2,
        BigDecimal importe3,
        String productoNombre) {
}
