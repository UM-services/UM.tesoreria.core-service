package um.tesoreria.core.hexagonal.chequera.sincronizacion.infrastructure.client.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record LegajoFacultadResponse(BigDecimal personaId, Integer documentoId, Integer facultadId,
                                      Long legajoId, Integer geograficaId, Long numeroLegajo, Integer lectivoId,
                                      OffsetDateTime fecha, Integer planId, Integer carreraId,
                                      String contrasenha, byte intercambio) {
}
