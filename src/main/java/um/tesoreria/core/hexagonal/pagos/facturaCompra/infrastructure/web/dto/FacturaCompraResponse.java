package um.tesoreria.core.hexagonal.pagos.facturaCompra.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record FacturaCompraResponse(
        Long proveedorMovimientoId,
        OffsetDateTime fechaContable,
        Integer ordenContable,
        String vinculo,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        boolean cuadra,
        List<FacturaCompraAsientoLineaResponse> lineas) {
}
