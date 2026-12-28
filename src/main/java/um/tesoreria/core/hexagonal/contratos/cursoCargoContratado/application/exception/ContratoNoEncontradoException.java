package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.exception;

public class ContratoNoEncontradoException extends RuntimeException {

    public ContratoNoEncontradoException(Long contratoId) {
        super("Cannot find Contrato " + contratoId);
    }

}
