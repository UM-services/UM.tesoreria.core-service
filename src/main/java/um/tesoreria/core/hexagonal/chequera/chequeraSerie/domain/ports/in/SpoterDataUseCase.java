package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.SpoterData;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Optional;

public interface SpoterDataUseCase {

    Optional<SpoterData> findOptionalByUnique(BigDecimal personaId, Integer documentoId, Integer facultadId,
                                              Integer geograficaId, Integer lectivoId);

    SpoterData add(SpoterData spoterData);

    SpoterData addSpoterData(Long spoterDataId, BigDecimal personaId, Integer documentoId, String apellido,
                             String nombre, Integer facultadId, Integer geograficaId, Integer lectivoId,
                             Integer planId, Integer carreraId, String emailPersonal, String celular,
                             byte status, String message, Integer tipoChequeraId, Long chequeraSerieId,
                             Integer alternativaId);

}
