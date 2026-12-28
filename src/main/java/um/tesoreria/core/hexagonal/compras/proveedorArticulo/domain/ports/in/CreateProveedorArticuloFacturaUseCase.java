package um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in;

import java.math.BigDecimal;

public interface CreateProveedorArticuloFacturaUseCase {

    void create(Request request);

    record Request(
            Long proveedorMovimientoId,
            Integer orden,
            Long articuloId,
            BigDecimal cantidad,
            String concepto,
            BigDecimal precioUnitario,
            BigDecimal precioFinal,
            BigDecimal entregado,
            BigDecimal asignado) {
    }
}
