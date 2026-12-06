package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model;

/**
 * Gravedad de una inconsistencia detectada durante la generación de un archivo.
 *
 * <p>{@link #BLOQUEANTE} impide generar el archivo (por ejemplo, un código de barras inválido en
 * PagoMisCuentas o Click de Pagos). {@link #ADVERTENCIA} se informa pero no bloquea (por ejemplo,
 * una cuota pagada que se excluye del archivo).</p>
 */
public enum SeveridadInconsistencia {
    BLOQUEANTE,
    ADVERTENCIA
}
