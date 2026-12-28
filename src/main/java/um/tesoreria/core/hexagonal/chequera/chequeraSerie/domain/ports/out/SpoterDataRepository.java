package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.SpoterData;

import java.math.BigDecimal;
import java.util.Optional;

public interface SpoterDataRepository {
    Optional<SpoterData> findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndGeograficaIdAndLectivoId(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer geograficaId, Integer lectivoId);
    SpoterData save(SpoterData spoterData);
}
