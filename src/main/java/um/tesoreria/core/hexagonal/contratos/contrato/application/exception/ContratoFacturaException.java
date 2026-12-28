package um.tesoreria.core.hexagonal.contratos.contrato.application.exception;

import java.math.BigDecimal;

public class ContratoFacturaException extends RuntimeException {
    private static final long serialVersionUID = 4383675677547462027L;

    public ContratoFacturaException(Long contratofacturaId) {
        super("Cannot find ContratoFactura " + contratofacturaId);
    }

    public ContratoFacturaException(BigDecimal personaId, Integer documentoId) {
        super("Cannot find ContratoFactura " + personaId + "/" + documentoId);
    }
}
