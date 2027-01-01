package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.application.exception;


public class ChequeraAlternativaException extends RuntimeException {

    private static final long serialVersionUID = -8064240347168513032L;

    public ChequeraAlternativaException(Integer facultadId, Integer tipochequeraId, Long chequeraserieId,
            Integer productoId, Integer alternativaId) {
        super("Cannot find ChequeraAlternativa " + facultadId + "/" + tipochequeraId + "/" + chequeraserieId + "/"
                + productoId + "/" + alternativaId);
    }

}
