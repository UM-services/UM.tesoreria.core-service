package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Copia acotada de una cuota de diseño ({@code lectivo_cuota}) para el fallback de la P.A.
 */
public record ReferenciaCuotaDiseno(
        Integer facultadId,
        Integer lectivoId,
        Integer tipoChequeraId,
        Integer productoId,
        Integer alternativaId,
        Integer cuotaId,
        OffsetDateTime vencimiento1,
        OffsetDateTime vencimiento2,
        BigDecimal importe1) {

    public String key() {
        return "diseno:" + facultadId + "." + lectivoId + "." + tipoChequeraId + "." + productoId
                + "." + alternativaId + "." + cuotaId;
    }
}
