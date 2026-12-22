package um.tesoreria.core.hexagonal.chequera.proceso.domain.model;

public record InicioJobProceso(
        Long jobId,
        int totalTareas,
        String estado,
        String errorCodigo,
        String errorMensaje) {
}
