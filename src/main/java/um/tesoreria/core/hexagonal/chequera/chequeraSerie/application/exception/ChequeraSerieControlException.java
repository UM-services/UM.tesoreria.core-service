package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception;

import java.text.MessageFormat;

public class ChequeraSerieControlException extends RuntimeException {

    private static final long serialVersionUID = 2398415338213392637L;

    public ChequeraSerieControlException(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        super("Cannot find ChequeraSerieControl " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId);
    }

    public ChequeraSerieControlException(Long chequeraSerieControlId) {
        super("Cannot find ChequeraSerieControl " + chequeraSerieControlId);
    }

    public ChequeraSerieControlException(Integer facultadId, Integer tipoChequeraId) {
        super(MessageFormat.format("Cannot find ChequeraSerieControl {0}/{1}", facultadId, tipoChequeraId));
    }
}
