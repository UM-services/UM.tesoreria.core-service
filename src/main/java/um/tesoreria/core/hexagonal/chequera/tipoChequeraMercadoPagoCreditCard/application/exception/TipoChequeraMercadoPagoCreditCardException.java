package um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.application.exception;

public class TipoChequeraMercadoPagoCreditCardException extends RuntimeException {

    public TipoChequeraMercadoPagoCreditCardException(Integer tipoChequeraId, Integer alternativaId) {
        super("Cannot find TipoChequeraMercadoPagoCreditCard " + tipoChequeraId + "/" + alternativaId);
    }
}
