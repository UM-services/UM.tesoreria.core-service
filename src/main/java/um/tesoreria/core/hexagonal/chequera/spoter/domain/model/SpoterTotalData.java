package um.tesoreria.core.hexagonal.chequera.spoter.domain.model;

import java.math.BigDecimal;

public record SpoterTotalData(Integer productoId, BigDecimal total) {
}
