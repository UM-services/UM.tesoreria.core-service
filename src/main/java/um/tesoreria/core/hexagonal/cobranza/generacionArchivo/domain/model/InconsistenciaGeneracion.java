package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model;

/**
 * Inconsistencia detectada durante la previsualización o la generación de un archivo de cobranza.
 *
 * <p>Además del {@code chequeraCuotaId} o {@code debitoId} técnico, lleva una {@link CuotaReferencia}
 * con los datos que permiten identificar al dueño de la chequera y la cuota (legacy
 * {@code frmGenerarPMC}), una {@link SeveridadInconsistencia} para distinguir lo que bloquea la
 * generación y una {@link CausaInconsistencia} para indicar qué corregir (código de barras, datos
 * de la cuota o exclusión).</p>
 */
public record InconsistenciaGeneracion(
        Long chequeraCuotaId,
        Long debitoId,
        String descripcion,
        SeveridadInconsistencia severidad,
        CausaInconsistencia causa,
        CuotaReferencia referencia) {

    /** Compatibilidad con usos/tests previos: advertencia de datos sin referencia. */
    public InconsistenciaGeneracion(Long chequeraCuotaId, Long debitoId, String descripcion) {
        this(chequeraCuotaId, debitoId, descripcion, SeveridadInconsistencia.ADVERTENCIA,
                CausaInconsistencia.DATOS_CUOTA, null);
    }

    /** Compatibilidad: causa de datos por defecto. */
    public InconsistenciaGeneracion(Long chequeraCuotaId, Long debitoId, String descripcion,
                                    SeveridadInconsistencia severidad, CuotaReferencia referencia) {
        this(chequeraCuotaId, debitoId, descripcion, severidad, CausaInconsistencia.DATOS_CUOTA, referencia);
    }

    public static InconsistenciaGeneracion barcode(Long chequeraCuotaId, String descripcion,
                                                   CuotaReferencia referencia) {
        return new InconsistenciaGeneracion(chequeraCuotaId, null, descripcion,
                SeveridadInconsistencia.BLOQUEANTE, CausaInconsistencia.CODIGO_BARRAS, referencia);
    }

    public static InconsistenciaGeneracion datos(Long chequeraCuotaId, String descripcion,
                                                 CuotaReferencia referencia) {
        return new InconsistenciaGeneracion(chequeraCuotaId, null, descripcion,
                SeveridadInconsistencia.ADVERTENCIA, CausaInconsistencia.DATOS_CUOTA, referencia);
    }

    public static InconsistenciaGeneracion exclusion(Long chequeraCuotaId, String descripcion,
                                                     CuotaReferencia referencia) {
        return new InconsistenciaGeneracion(chequeraCuotaId, null, descripcion,
                SeveridadInconsistencia.ADVERTENCIA, CausaInconsistencia.EXCLUSION, referencia);
    }

    public static InconsistenciaGeneracion datosDebito(Long debitoId, String descripcion,
                                                       CuotaReferencia referencia) {
        return new InconsistenciaGeneracion(null, debitoId, descripcion,
                SeveridadInconsistencia.ADVERTENCIA, CausaInconsistencia.DATOS_CUOTA, referencia);
    }

    public static InconsistenciaGeneracion resumen(String descripcion) {
        return new InconsistenciaGeneracion(null, null, descripcion,
                SeveridadInconsistencia.ADVERTENCIA, CausaInconsistencia.EXCLUSION, null);
    }

    public boolean esBloqueante() {
        return severidad == SeveridadInconsistencia.BLOQUEANTE;
    }

}
