package um.tesoreria.core.hexagonal.chequera.proceso.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.BloqueoProceso;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.EstadoJobProceso;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.InicioJobProceso;

import java.util.List;
import java.util.Optional;

public interface ProcesoChequeraGateway {

    Optional<BloqueoProceso> ocupado(Integer lectivoId, Integer facultadId, Integer geograficaId);

    void tomar(Integer lectivoId, Integer facultadId, Integer geograficaId, String tipo, Long refId,
               String usuarioLogin);

    void liberar(Integer lectivoId, Integer facultadId, Integer geograficaId);

    List<BloqueoProceso> todos();

    InicioJobProceso iniciarEmision(Integer lectivoId, Integer facultadId, Integer geograficaId,
                                    Integer claseChequeraId, boolean soloNoEnviadas, boolean soloClasesEnviables,
                                    boolean forzarDeuda);

    EstadoJobProceso resumenEmision(Long jobId);

    boolean cancelarEmision(Long jobId);

    InicioJobProceso iniciarEnvio(String operacion, Integer lectivoId, Integer facultadId, Integer geograficaId,
                                  boolean soloNoEnviadas, boolean codigoBarras);

    EstadoJobProceso resumenEnvio(Long jobId);

    boolean cancelarEnvio(Long jobId);

    long contarMailingsActivos();

    Optional<String> findUsuarioLogin(Long usuarioId);
}
