package um.tesoreria.core.hexagonal.chequera.tipoChequera.application.exception;

public class TipoChequeraSedeException extends RuntimeException {
    private static final long serialVersionUID = 1524964774034800849L;

    public TipoChequeraSedeException(Integer tipochequeraId) {
        super("Cannot find TipoChequeraSede " + tipochequeraId);
    }
}
