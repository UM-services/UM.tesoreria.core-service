package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception;

public class FacturacionElectronicaChequeraNotFoundException extends RuntimeException {

    public FacturacionElectronicaChequeraNotFoundException(String message) {
        super(message);
    }
}
