package um.tesoreria.core.hexagonal.contable.balance.domain.model;

import java.math.BigDecimal;
import java.util.List;

public record MayorCuentaResponse(BigDecimal numeroCuenta, String nombre, MayorSaldoInicialResponse saldoInicial,
                                  List<MayorMovimientoResponse> movimientos, BigDecimal totalDebe,
                                  BigDecimal totalHaber, BigDecimal saldoFinal) {
}
