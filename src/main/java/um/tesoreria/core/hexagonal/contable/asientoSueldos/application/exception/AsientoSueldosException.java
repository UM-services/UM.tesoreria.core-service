package um.tesoreria.core.hexagonal.contable.asientoSueldos.application.exception;

import org.springframework.http.HttpStatus;

/** Errores de negocio del asiento de sueldos de haberes. */
public class AsientoSueldosException extends RuntimeException {

    public enum Codigo {
        SIN_LINEAS(HttpStatus.BAD_REQUEST),
        LINEA_INVALIDA(HttpStatus.BAD_REQUEST),
        CUENTA_INEXISTENTE(HttpStatus.BAD_REQUEST),
        ASIENTO_INEXISTENTE(HttpStatus.NOT_FOUND),
        ORDEN_AJENO(HttpStatus.CONFLICT);

        private final HttpStatus status;

        Codigo(HttpStatus status) {
            this.status = status;
        }

        public HttpStatus status() {
            return status;
        }
    }

    private final Codigo codigo;

    public AsientoSueldosException(Codigo codigo, String message) {
        super(message);
        this.codigo = codigo;
    }

    public Codigo getCodigo() {
        return codigo;
    }
}
