package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model;

import java.math.BigDecimal;

public record OrdenPagoBancaria(Long bancariaId, String banco, String numero, BigDecimal numeroCuenta) {
}
