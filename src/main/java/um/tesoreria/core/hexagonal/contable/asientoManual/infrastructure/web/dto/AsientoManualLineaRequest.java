package um.tesoreria.core.hexagonal.contable.asientoManual.infrastructure.web.dto;

import java.math.BigDecimal;

public record AsientoManualLineaRequest(
        BigDecimal numeroCuenta,
        Byte debita,
        BigDecimal importe) {
}
