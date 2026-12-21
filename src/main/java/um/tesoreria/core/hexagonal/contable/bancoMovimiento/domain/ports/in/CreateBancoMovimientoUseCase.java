package um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.model.BancoMovimiento;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface CreateBancoMovimientoUseCase {

    BancoMovimiento createBancoMovimiento(BancoMovimiento bancoMovimiento);

    BancoMovimiento createBancoMovimiento(BancoMovimientoRequest request);

    record BancoMovimientoRequest(
            Long bancariaId,
            OffsetDateTime fecha,
            Long orden,
            String tipo,
            String numeroComprobante,
            String concepto,
            BigDecimal importe,
            BigDecimal numeroCuenta,
            Byte debita,
            OffsetDateTime fechaConciliacion,
            Byte anulado,
            OffsetDateTime fechaContable,
            Integer ordenContable,
            Long valorMovimientoId) {
    }
}
