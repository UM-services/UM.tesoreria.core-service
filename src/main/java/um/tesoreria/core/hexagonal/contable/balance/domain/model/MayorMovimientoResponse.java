package um.tesoreria.core.hexagonal.contable.balance.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record MayorMovimientoResponse(
        OffsetDateTime fechaContable,
        Integer ordenContable,
        Integer ejercicioId,
        String ejercicioNombre,
        String comprobante,
        String proveedor,
        String concepto,
        String ordenPago,
        String beneficiario,
        BigDecimal debe,
        BigDecimal haber,
        BigDecimal saldo,
        String ordenPagoValor,
        String valor,
        Long numeroValor,
        BigDecimal importeValor) {
}
