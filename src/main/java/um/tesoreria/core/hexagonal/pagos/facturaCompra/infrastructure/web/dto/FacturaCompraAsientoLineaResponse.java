package um.tesoreria.core.hexagonal.pagos.facturaCompra.infrastructure.web.dto;

import java.math.BigDecimal;

public record FacturaCompraAsientoLineaResponse(
        BigDecimal numeroCuenta,
        String nombreCuenta,
        Byte debita,
        BigDecimal importe) {
}
