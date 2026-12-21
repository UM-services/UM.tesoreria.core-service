package um.tesoreria.core.hexagonal.compras.compra.application.exception;

import java.util.List;

public class ComprobanteAnulacionException extends RuntimeException {

    private static final long serialVersionUID = -5591182513170215287L;

    public static final String YA_ANULADA = "YA_ANULADA";
    public static final String COSTOS_ASIGNADOS = "COSTOS_ASIGNADOS";

    private final List<String> motivos;

    public ComprobanteAnulacionException(List<String> motivos) {
        super("No se puede anular el comprobante: " + String.join(", ", motivos));
        this.motivos = List.copyOf(motivos);
    }

    public List<String> getMotivos() {
        return motivos;
    }
}
