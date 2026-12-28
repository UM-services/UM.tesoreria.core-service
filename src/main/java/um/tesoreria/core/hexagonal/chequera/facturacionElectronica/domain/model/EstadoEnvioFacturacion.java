package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model;

public enum EstadoEnvioFacturacion {
    PENDIENTE,
    ENVIANDO,
    ENVIADA,
    ERROR_TRANSITORIO,
    ERROR_DEFINITIVO
}
