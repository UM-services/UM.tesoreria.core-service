package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception;

import java.text.MessageFormat;

public class FacturacionElectronicaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public FacturacionElectronicaException() {
        super("Cannot find FacturacionElectronica");
    }

    public FacturacionElectronicaException(String key, Long id) {
        super(MessageFormat.format("Cannot find {0} -> {1}", key, id));
    }
}
