package um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception;

import org.springframework.http.HttpStatus;

public class AsientoInflacionException extends RuntimeException {

    public enum Codigo {
        EJERCICIO_INEXISTENTE(HttpStatus.NOT_FOUND),
        EJERCICIO_BLOQUEADO(HttpStatus.CONFLICT),
        VARIANTE_INVALIDA(HttpStatus.BAD_REQUEST);

        private final HttpStatus status;

        Codigo(HttpStatus status) {
            this.status = status;
        }

        public HttpStatus status() {
            return status;
        }
    }

    private final Codigo codigo;

    public AsientoInflacionException(Codigo codigo, String message) {
        super(message);
        this.codigo = codigo;
    }

    public Codigo getCodigo() {
        return codigo;
    }

}