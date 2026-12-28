package um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface CreateValorMovimientoUseCase {

    ValorMovimiento createValorMovimiento(ValorMovimiento valorMovimiento);

    ValorMovimiento createValorMovimiento(ValorMovimientoRequest request);

    record ValorMovimientoRequest(
            Integer valorId,
            OffsetDateTime fechaEmision,
            Long numero,
            Long bancariaIdOrigen,
            OffsetDateTime fechaEfectivizacion,
            BigDecimal importe,
            String estado,
            String nombreTitular,
            String cuitTitular,
            Long reemplazo,
            OffsetDateTime fechaContable,
            Integer ordenContable,
            String letras,
            OffsetDateTime fechaContableAnulacion,
            Integer ordenContableAnulacion) {
    }
}
