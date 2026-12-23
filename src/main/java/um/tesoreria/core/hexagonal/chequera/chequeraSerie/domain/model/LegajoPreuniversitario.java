package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record LegajoPreuniversitario(Long legajoId, BigDecimal personaId, Integer documentoId, Integer facultadId,
                                     Long numeroLegajo, OffsetDateTime fecha, Integer lectivoId,
                                     Integer geograficaId) {
    public String jsonify() {
        return toString();
    }
}
