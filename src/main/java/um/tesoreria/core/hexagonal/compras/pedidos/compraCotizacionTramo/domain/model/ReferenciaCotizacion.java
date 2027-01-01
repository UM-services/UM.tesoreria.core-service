package um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacionTramo.domain.model;

import java.math.BigDecimal;

public record ReferenciaCotizacion(Integer ejercicioId, BigDecimal importe) {
}
