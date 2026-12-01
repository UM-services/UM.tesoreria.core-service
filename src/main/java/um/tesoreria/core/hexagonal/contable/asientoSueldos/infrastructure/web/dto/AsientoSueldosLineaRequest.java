package um.tesoreria.core.hexagonal.contable.asientoSueldos.infrastructure.web.dto;

import java.math.BigDecimal;

public record AsientoSueldosLineaRequest(
        BigDecimal numeroCuenta,
        Byte debita,
        BigDecimal importe,
        String concepto) {
}
