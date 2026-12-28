package um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.model;

import java.math.BigDecimal;

public record ReferenciaAutoridad(Integer ejercicioId, BigDecimal importe) {
}
