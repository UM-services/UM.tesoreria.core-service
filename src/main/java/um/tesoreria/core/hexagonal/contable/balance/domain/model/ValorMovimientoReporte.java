package um.tesoreria.core.hexagonal.contable.balance.domain.model;

import java.math.BigDecimal;

public record ValorMovimientoReporte(Long valorMovimientoId, Integer valorId, Long numero, BigDecimal importe) {
}
