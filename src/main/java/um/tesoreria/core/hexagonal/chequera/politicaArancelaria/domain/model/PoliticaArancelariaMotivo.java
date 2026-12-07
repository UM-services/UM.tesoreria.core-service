package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

/** Motivo por el que una cuota o una serie no se procesa. */
public enum PoliticaArancelariaMotivo {
    PAGADA,
    BAJA,
    COMPENSADA,
    PAGADA_ENTRE_SELECCION_Y_UPDATE,
    SIN_TERCER_VENCIMIENTO,
    SIN_IMPORTE,
    CUOTA_INCONSISTENTE,
    TERCER_VENCIMIENTO_NO_POSTERIOR,
    CON_PAGO_REGISTRADO,
    CHEQUERA_DE_BAJA,
    BORRADOR_ABIERTO,
    SIN_ALTERNATIVA,
    LECTIVO_FUTURO,
    SIN_SERIE,
    CODIGO_BARRAS_INVALIDO,
    ERROR_CALCULO
}
