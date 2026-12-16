package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model;

public enum EstadoTrabajoFacturacion {
    PENDIENTE,
    EN_PROCESO,
    EMITIDA,
    ERROR_TRANSITORIO,
    RECHAZADA,
    REQUIERE_REVISION
}
