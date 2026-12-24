package um.tesoreria.core.hexagonal.contable.asientoCierre.infrastructure.web.dto;

import java.math.BigDecimal;

public record CierreLineaRequest(
        BigDecimal numeroCuenta,
        Byte debita,
        BigDecimal importe) {
}
