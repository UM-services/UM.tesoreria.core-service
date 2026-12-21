package um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model;

import java.math.BigDecimal;

public record SincronizacionSerieData(BigDecimal personaId, Integer documentoId) {
}
