package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

/** Estado de una corrida masiva de P.A. */
public enum PoliticaArancelariaJobEstado {
    PENDIENTE,
    EN_PROCESO,
    COMPLETADO,
    CANCELADO,
    ERROR
}
