package um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model;

import java.math.BigDecimal;

public record PersonaFileData(Long uniqueId, BigDecimal personaId, Integer documentoId, String apellido,
                              String nombre) {
}
