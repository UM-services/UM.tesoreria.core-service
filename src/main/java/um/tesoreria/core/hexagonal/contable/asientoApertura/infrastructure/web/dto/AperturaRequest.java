package um.tesoreria.core.hexagonal.contable.asientoApertura.infrastructure.web.dto;

import java.util.List;

public record AperturaRequest(String concepto, List<AperturaLineaRequest> lineas) {
}
