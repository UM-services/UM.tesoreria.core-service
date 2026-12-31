package um.tesoreria.core.hexagonal.contable.asientoInflacion.infrastructure.web.dto;

import java.math.BigDecimal;

public record AsientoInflacionLineaResponse(BigDecimal numeroCuenta,
                                            String nombreCuenta,
                                            Byte debita,
                                            BigDecimal importe) {
}
