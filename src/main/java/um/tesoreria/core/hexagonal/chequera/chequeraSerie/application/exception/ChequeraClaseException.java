package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception;

public class ChequeraClaseException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ChequeraClaseException(Integer facultadId, java.math.BigDecimal personaId, Integer documentoId,
                                  Integer claseChequeraId, Integer lectivoId) {
        super("Cannot find ChequeraClase " + facultadId + "/" + personaId + "/" + documentoId + "/"
                + claseChequeraId + "/" + lectivoId);
    }

    public ChequeraClaseException() {
        super("Cannot find ChequeraClase");
    }
}
