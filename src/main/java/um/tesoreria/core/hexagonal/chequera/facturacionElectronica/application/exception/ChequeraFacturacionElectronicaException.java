package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception;

import java.text.MessageFormat;

public class ChequeraFacturacionElectronicaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ChequeraFacturacionElectronicaException(Long chequeraId, Boolean chequera) {
        super(MessageFormat.format("Cannot find ChequeraFacturacionElectronica ChequeraId={0}", chequeraId));
    }

    public ChequeraFacturacionElectronicaException(Long chequeraFacturacionElectronicaId) {
        super(MessageFormat.format("Cannot find ChequeraFacturacionElectronica ChequeraFacturacionElectronicaId={0}", chequeraFacturacionElectronicaId));
    }

}
