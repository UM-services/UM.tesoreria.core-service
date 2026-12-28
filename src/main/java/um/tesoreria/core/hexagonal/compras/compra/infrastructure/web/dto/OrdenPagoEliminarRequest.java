package um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.dto;

import java.util.List;

public record OrdenPagoEliminarRequest(List<Long> proveedorMovimientoIds) {
}
