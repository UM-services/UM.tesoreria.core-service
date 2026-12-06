package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.exception;

import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.InconsistenciaGeneracion;

import java.util.List;

/**
 * Bloquea una generación por códigos de barras inconsistentes y transporta el detalle completo de
 * las boletas afectadas para que el frontend lo muestre en una tabla identificatoria.
 */
public class CodigosBarrasInconsistentesException extends RuntimeException {

    private final List<InconsistenciaGeneracion> inconsistencias;

    public CodigosBarrasInconsistentesException(String message,
                                                List<InconsistenciaGeneracion> inconsistencias) {
        super(message);
        this.inconsistencias = List.copyOf(inconsistencias);
    }

    public List<InconsistenciaGeneracion> getInconsistencias() {
        return inconsistencias;
    }

}
