package um.tesoreria.core.hexagonal.contable.contabilidad.application.exception;

import java.text.MessageFormat;
import java.time.OffsetDateTime;

public class EjercicioBloqueadoException extends RuntimeException {

    private static final long serialVersionUID = -3664445128796544585L;

    public EjercicioBloqueadoException(OffsetDateTime fechaContable) {
        super(MessageFormat.format("Ejercicio Bloqueado {0}", fechaContable));
    }

}
