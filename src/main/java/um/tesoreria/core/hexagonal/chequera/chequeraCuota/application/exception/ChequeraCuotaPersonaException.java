package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.exception;

import java.math.BigDecimal;

public class ChequeraCuotaPersonaException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ChequeraCuotaPersonaException(BigDecimal personaId, Integer documentoId, Integer facultadId,
                                         Integer anho, Integer mes) {
        super("Cannot find ChequeraCuotaPersona " + personaId + "/" + documentoId + "/" + facultadId
                + "/" + anho + "/" + mes);
    }
}
