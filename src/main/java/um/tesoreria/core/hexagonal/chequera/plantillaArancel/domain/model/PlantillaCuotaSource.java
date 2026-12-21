package um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PlantillaCuotaSource(Integer productoId, Integer alternativaId, Integer cuotaId, Integer mes,
                                   Integer anho, OffsetDateTime vencimiento1, BigDecimal importe1,
                                   OffsetDateTime vencimiento2, BigDecimal importe2,
                                   OffsetDateTime vencimiento3, BigDecimal importe3) {
}
