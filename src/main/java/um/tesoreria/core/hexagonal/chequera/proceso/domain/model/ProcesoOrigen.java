package um.tesoreria.core.hexagonal.chequera.proceso.domain.model;

/** Origen del proceso encadenado. Por ahora todos los pedidos llegan desde el envío masivo. */
public enum ProcesoOrigen {
    INCOMPLETAS,
    GENERACION,
    ENVIO
}
