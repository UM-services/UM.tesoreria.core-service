package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model;

import java.math.BigDecimal;

public record OrdenPagoUbicacionArticulo(BigDecimal numeroCuenta, String nombreUbicacion) {
}
