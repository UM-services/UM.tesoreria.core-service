package um.tesoreria.core.exception;

/**
 * La orden de pago no puede eliminarse: no es una candidata (ni anulada ni sueldo pendiente en 0)
 * o alguno de los ejercicios que tocaría el borrado está bloqueado.
 */
public class OrdenPagoNoEliminableException extends RuntimeException {

    private static final long serialVersionUID = 4318022675219641012L;

    public static final String NO_ELIMINABLE = "NO_ELIMINABLE";
    public static final String EJERCICIO_BLOQUEADO = "EJERCICIO_BLOQUEADO";

    private final String codigo;

    public OrdenPagoNoEliminableException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
