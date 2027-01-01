package um.tesoreria.core.hexagonal.chequera.proceso.domain.model;

public record EstadoJobProceso(
        Long jobId,
        String estado,
        int totalTareas,
        int tareasOk,
        int tareasOmitidas,
        int tareasError,
        String mensaje) {
}
