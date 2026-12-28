package um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in;

public interface EnvioProcesoUseCase {

    Resultado iniciarInterno(Filtro filtro);

    Job resumen(Long jobId);

    boolean cancelar(Long jobId);

    long contarMailingsActivos();

    record Filtro(String operacion, Integer lectivoId, Integer facultadId, Integer geograficaId,
                  boolean soloNoEnviadas, boolean codigoBarras) {
    }

    record Job(Long jobId, String estado, int totalTareas, int tareasOk, int tareasOmitidas, int tareasError,
               String mensaje) {
    }

    record Resultado(Job job, String errorCodigo, String errorMensaje) {
    }
}
