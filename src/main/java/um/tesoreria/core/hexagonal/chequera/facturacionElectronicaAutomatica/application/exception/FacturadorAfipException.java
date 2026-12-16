package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.exception;

public class FacturadorAfipException extends RuntimeException {

    public enum Tipo {
        TRANSITORIO,
        RECHAZO,
        INCIERTO
    }

    private final Tipo tipo;
    private final String codigo;

    public FacturadorAfipException(Tipo tipo, String codigo, String message) {
        super(message);
        this.tipo = tipo;
        this.codigo = codigo;
    }

    public FacturadorAfipException(Tipo tipo, String codigo, String message, Throwable cause) {
        super(message, cause);
        this.tipo = tipo;
        this.codigo = codigo;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public String getCodigo() {
        return codigo;
    }
}
