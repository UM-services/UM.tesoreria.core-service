package um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.exception;

import java.text.MessageFormat;

public class ProveedorArticuloException extends RuntimeException {

    public ProveedorArticuloException(Long proveedorArticuloId) {
        super(MessageFormat.format("Cannot find ProveedorArticulo {0}", proveedorArticuloId));
    }
}
