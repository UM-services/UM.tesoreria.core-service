package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model;

/**
 * Causa de una inconsistencia, para que la pantalla muestre qué hay que corregir y ofrezca la
 * acción adecuada.
 */
public enum CausaInconsistencia {
    /** El código de barras guardado no coincide con los importes/vencimientos de la cuota. */
    CODIGO_BARRAS,
    /** Los importes o vencimientos de la cuota son incoherentes entre sí. */
    DATOS_CUOTA,
    /** La cuota queda fuera del archivo por su estado (pagada, de baja, etc.). */
    EXCLUSION
}
