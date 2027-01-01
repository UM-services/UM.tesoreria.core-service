package um.tesoreria.core.hexagonal.contable.asientoCierre.infrastructure.web.dto;

import java.util.List;

public record CierreRequest(String concepto, List<CierreLineaRequest> lineas) {
}
