package um.tesoreria.core.hexagonal.chequera.emision.domain.ports.in;

public interface GeneracionProcesoUseCase {

    Resultado iniciarEmisionDirectaInterna(Filtro filtro);

    Job resumen(Long jobId);

    boolean cancelar(Long jobId);

    record Filtro(Integer lectivoId, Integer facultadId, Integer geograficaId, Integer claseChequeraId,
                  boolean soloNoEnviadas, boolean soloClasesEnviables, boolean forzarDeuda) {
    }

    record Job(Long jobId, String estado, int totalTareas, int tareasOk, int tareasOmitidas, int tareasError,
               String mensaje) {
    }

    record Resultado(Job job, String errorCodigo, String errorMensaje) {
    }
}
