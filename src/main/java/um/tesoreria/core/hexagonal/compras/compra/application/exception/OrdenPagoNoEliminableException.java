package um.tesoreria.core.hexagonal.compras.compra.application.exception;

/**
 * La orden de pago no puede eliminarse: no está anulada, un ejercicio que tocaría el borrado está
 * bloqueado o hay asientos, conciliación, costos, valores compartidos o saldos de factura que lo impiden.
 * Se lanza siempre antes de escribir.
 */
public class OrdenPagoNoEliminableException extends RuntimeException {

    private static final long serialVersionUID = 4318022675219641012L;

    public static final String NO_ELIMINABLE = "NO_ELIMINABLE";
    public static final String EJERCICIO_BLOQUEADO = "EJERCICIO_BLOQUEADO";
    public static final String ASIENTO_PROPIO = "ASIENTO_PROPIO";
    public static final String ASIENTO_VALOR = "ASIENTO_VALOR";
    public static final String BANCO_CONCILIADO = "BANCO_CONCILIADO";
    public static final String VALOR_COMPARTIDO = "VALOR_COMPARTIDO";
    public static final String VALOR_NO_ANULADO = "VALOR_NO_ANULADO";
    public static final String COSTOS_ASIGNADOS = "COSTOS_ASIGNADOS";
    public static final String FACTURA_INCONSISTENTE = "FACTURA_INCONSISTENTE";

    private final String codigo;

    public OrdenPagoNoEliminableException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
