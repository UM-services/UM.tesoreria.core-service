package um.tesoreria.core.hexagonal.contable.asientoManual.infrastructure.web.dto;

import java.math.BigDecimal;

public record AsientoManualLineaResponse(
        BigDecimal numeroCuenta,
        String nombreCuenta,
        Byte debita,
        BigDecimal importe) {
}
