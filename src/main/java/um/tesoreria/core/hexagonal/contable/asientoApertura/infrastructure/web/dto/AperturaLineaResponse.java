package um.tesoreria.core.hexagonal.contable.asientoApertura.infrastructure.web.dto;

import java.math.BigDecimal;

public record AperturaLineaResponse(
        BigDecimal numeroCuenta,
        String nombreCuenta,
        Byte debita,
        BigDecimal importe) {
}
