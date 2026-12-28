package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

public enum PoliticaArancelariaEstadoConsistencia {
    CONSISTENTE,
    INCONSISTENTE,
    ACTUALIZADO,
    CREADO,
    SIN_CONTEXTO,
    SIN_PREFERENCIA,
    SIN_VENCIMIENTO_VIGENTE,
    CUOTA_NO_APLICA,
    CUOTA_NO_ENCONTRADA,
    PREFERENCIA_NO_ENCONTRADA,
    ERROR
}
