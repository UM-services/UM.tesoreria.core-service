package um.tesoreria.core.hexagonal.contable.asientoApertura.infrastructure.web.dto;

import java.math.BigDecimal;

public record AperturaLineaRequest(
        BigDecimal numeroCuenta,
        Byte debita,
        BigDecimal importe) {
}
