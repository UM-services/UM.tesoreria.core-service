package um.tesoreria.core.hexagonal.chequera.proceso.domain.model;

import java.util.List;

/**
 * Estados del proceso encadenado. Las tres fases son jobs hijos independientes; el proceso sólo
 * las coordina y conserva el bloqueo del alcance hasta {@link #COMPLETADO}, {@link #CANCELADO}
 * o {@link #ERROR}.
 */
public enum ProcesoEstado {
    PENDIENTE,
    EMITIENDO,
    EXTENDIENDO,
    ENVIANDO,
    COMPLETADO,
    CANCELADO,
    ERROR;

    public boolean terminal() {
        return this == COMPLETADO || this == CANCELADO || this == ERROR;
    }

    public static List<ProcesoEstado> noTerminales() {
        return List.of(PENDIENTE, EMITIENDO, EXTENDIENDO, ENVIANDO);
    }
}
