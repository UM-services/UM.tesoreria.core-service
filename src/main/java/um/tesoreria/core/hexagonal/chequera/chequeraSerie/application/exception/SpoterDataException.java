package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception;

import java.math.BigDecimal;
import java.text.MessageFormat;

public class SpoterDataException extends RuntimeException {
    public SpoterDataException(BigDecimal personaId, Integer documentoId, Integer facultadId,
                               Integer geograficaId, Integer lectivoId) {
        super(MessageFormat.format("Cannot find SpoterDate {0}/{1}/{2}/{3}/{4}", personaId, documentoId, facultadId,
                geograficaId, lectivoId));
    }
}
