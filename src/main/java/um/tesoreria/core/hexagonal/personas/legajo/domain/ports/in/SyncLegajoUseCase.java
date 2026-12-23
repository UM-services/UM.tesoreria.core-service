package um.tesoreria.core.hexagonal.personas.legajo.domain.ports.in;

import um.tesoreria.core.hexagonal.personas.legajo.domain.model.Legajo;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

public interface SyncLegajoUseCase {

    record LegajoInfo(Long legajoId, Integer planId, Integer carreraId) {
    }

    Optional<LegajoInfo> findInfo(Integer facultadId, BigDecimal personaId, Integer documentoId);

    void save(Long legajoId, BigDecimal personaId, Integer documentoId, Integer facultadId, Long numeroLegajo,
              OffsetDateTime fecha, Integer lectivoId, Integer planId, Integer carreraId, Integer geograficaId,
              String contrasenha, byte intercambio, byte tieneCarrera);

    void ensureSpoterLegajo(Integer facultadId, BigDecimal personaId, Integer documentoId, Integer lectivoId,
                            Integer planId, Integer carreraId, Integer geograficaId);

    Legajo ensurePreuniversitarioLegajo(Integer facultadId, BigDecimal personaId, Integer documentoId,
                                        Integer lectivoId, Integer geograficaId);
}
