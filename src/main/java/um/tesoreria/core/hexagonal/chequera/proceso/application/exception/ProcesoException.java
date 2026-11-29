package um.tesoreria.core.hexagonal.chequera.proceso.application.exception;

import lombok.Getter;

/** Error de negocio del proceso encadenado; el código es parte del contrato REST. */
@Getter
public class ProcesoException extends RuntimeException {

    private final String codigo;

    public ProcesoException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }
}
