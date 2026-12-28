package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model;

import java.math.BigDecimal;

public record DeudaCalculada(BigDecimal deuda, int cuotas) {
}
