package um.tesoreria.core.hexagonal.compras.compra.application.exception;

public class PermisoInsuficienteException extends RuntimeException {

    private static final long serialVersionUID = 4423910267180015241L;

    private final String clave;

    public PermisoInsuficienteException(String clave) {
        super("Permiso requerido: " + clave);
        this.clave = clave;
    }

    public String getClave() {
        return clave;
    }
}
