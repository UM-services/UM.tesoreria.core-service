package um.tesoreria.core.hexagonal.contable.balance.application.exception;

import org.springframework.http.HttpStatus;

public class MayorConsultaException extends RuntimeException {

    public enum Codigo {
        FECHAS_REQUERIDAS(HttpStatus.BAD_REQUEST),
        SELECCION_INVALIDA(HttpStatus.CONFLICT),
        DESDE_POSTERIOR(HttpStatus.CONFLICT),
        FUERA_DE_EJERCICIO(HttpStatus.CONFLICT),
        EJERCICIOS_NO_CONSECUTIVOS(HttpStatus.CONFLICT),
        RANGO_SIN_CUENTAS(HttpStatus.CONFLICT),
        CUENTA_INEXISTENTE(HttpStatus.NOT_FOUND);

        private final HttpStatus status;

        Codigo(HttpStatus status) {
            this.status = status;
        }

        public HttpStatus status() {
            return status;
        }
    }

    private final Codigo codigo;

    public MayorConsultaException(Codigo codigo, String message) {
        super(message);
        this.codigo = codigo;
    }

    public Codigo getCodigo() {
        return codigo;
    }
}
