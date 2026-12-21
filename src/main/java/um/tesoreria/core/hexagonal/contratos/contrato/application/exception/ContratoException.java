package um.tesoreria.core.hexagonal.contratos.contrato.application.exception;

public class ContratoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ContratoException(Long contratoId) {
        super("Cannot find Contrato " + contratoId);
    }
}
