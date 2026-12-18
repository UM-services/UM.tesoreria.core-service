package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model;

public enum EstadoEnvioFacturacion {
    PENDIENTE,
    ENVIANDO,
    ENVIADA,
    ERROR_TRANSITORIO,
    ERROR_DEFINITIVO
}
