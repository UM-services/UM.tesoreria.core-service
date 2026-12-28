package um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.dto;

import java.util.List;

public record OrdenPagoEliminarResponse(List<OrdenPagoEliminableResponse> eliminadas, List<Rechazada> rechazadas) {

    public record Rechazada(Long proveedorMovimientoId, String codigo, String mensaje) {
    }
}
