package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

/** Estado de una tarea (persona) o de una cuota dentro de una corrida de P.A. */
public enum PoliticaArancelariaTareaEstado {
    PENDIENTE,
    OK,
    OMITIDA,
    ERROR,
    CANCELADA
}
