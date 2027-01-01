package um.tesoreria.core.hexagonal.contable.asientoCierre.infrastructure.web.dto;

import java.math.BigDecimal;

public record CierreLineaResponse(
        BigDecimal numeroCuenta,
        String nombreCuenta,
        Byte debita,
        BigDecimal importe) {
}
