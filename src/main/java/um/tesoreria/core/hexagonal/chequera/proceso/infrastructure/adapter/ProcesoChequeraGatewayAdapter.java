package um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.alcance.domain.ports.in.AlcanceLockUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.in.GeneracionProcesoUseCase;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in.EnvioProcesoUseCase;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.BloqueoProceso;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.EstadoJobProceso;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.InicioJobProceso;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.ports.out.ProcesoChequeraGateway;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProcesoChequeraGatewayAdapter implements ProcesoChequeraGateway {

    private final AlcanceLockUseCase alcanceLockUseCase;
    private final GeneracionProcesoUseCase generacionProcesoUseCase;
    private final EnvioProcesoUseCase envioProcesoUseCase;
    private final GetUsuarioByIdUseCase getUsuarioByIdUseCase;

    @Override
    public Optional<BloqueoProceso> ocupado(Integer lectivoId, Integer facultadId, Integer geograficaId) {
        return alcanceLockUseCase.ocupado(alcance(lectivoId, facultadId, geograficaId))
                .map(lock -> toBloqueo(lock.lectivoId(), lock.facultadId(), lock.geograficaId(), lock.tipo(),
                        lock.refId(), lock.usuarioLogin()));
    }

    @Override
    public void tomar(Integer lectivoId, Integer facultadId, Integer geograficaId, String tipo, Long refId,
                      String usuarioLogin) {
        alcanceLockUseCase.tomar(alcance(lectivoId, facultadId, geograficaId), tipo, refId, usuarioLogin);
    }

    @Override
    public void liberar(Integer lectivoId, Integer facultadId, Integer geograficaId) {
        alcanceLockUseCase.liberar(alcance(lectivoId, facultadId, geograficaId));
    }

    @Override
    public List<BloqueoProceso> todos() {
        return alcanceLockUseCase.todos().stream()
                .map(lock -> toBloqueo(lock.lectivoId(), lock.facultadId(), lock.geograficaId(), lock.tipo(),
                        lock.refId(), lock.usuarioLogin()))
                .toList();
    }

    @Override
    public InicioJobProceso iniciarEmision(Integer lectivoId, Integer facultadId, Integer geograficaId,
                                           Integer claseChequeraId, boolean soloNoEnviadas,
                                           boolean soloClasesEnviables, boolean forzarDeuda) {
        var resultado = generacionProcesoUseCase.iniciarEmisionDirectaInterna(
                new GeneracionProcesoUseCase.Filtro(lectivoId, facultadId, geograficaId, claseChequeraId,
                        soloNoEnviadas, soloClasesEnviables, forzarDeuda));
        var job = resultado.job();
        return new InicioJobProceso(job == null ? null : job.jobId(), job == null ? 0 : job.totalTareas(),
                job == null ? null : job.estado(), resultado.errorCodigo(), resultado.errorMensaje());
    }

    @Override
    public EstadoJobProceso resumenEmision(Long jobId) {
        var job = generacionProcesoUseCase.resumen(jobId);
        return new EstadoJobProceso(job.jobId(), job.estado(), job.totalTareas(), job.tareasOk(),
                job.tareasOmitidas(), job.tareasError(), job.mensaje());
    }

    @Override
    public boolean cancelarEmision(Long jobId) {
        return generacionProcesoUseCase.cancelar(jobId);
    }

    @Override
    public InicioJobProceso iniciarEnvio(String operacion, Integer lectivoId, Integer facultadId,
                                         Integer geograficaId, boolean soloNoEnviadas, boolean codigoBarras) {
        var resultado = envioProcesoUseCase.iniciarInterno(new EnvioProcesoUseCase.Filtro(operacion, lectivoId,
                facultadId, geograficaId, soloNoEnviadas, codigoBarras));
        var job = resultado.job();
        return new InicioJobProceso(job == null ? null : job.jobId(), job == null ? 0 : job.totalTareas(),
                job == null ? null : job.estado(), resultado.errorCodigo(), resultado.errorMensaje());
    }

    @Override
    public EstadoJobProceso resumenEnvio(Long jobId) {
        var job = envioProcesoUseCase.resumen(jobId);
        return new EstadoJobProceso(job.jobId(), job.estado(), job.totalTareas(), job.tareasOk(),
                job.tareasOmitidas(), job.tareasError(), job.mensaje());
    }

    @Override
    public boolean cancelarEnvio(Long jobId) {
        return envioProcesoUseCase.cancelar(jobId);
    }

    @Override
    public long contarMailingsActivos() {
        return envioProcesoUseCase.contarMailingsActivos();
    }

    @Override
    public Optional<String> findUsuarioLogin(Long usuarioId) {
        return getUsuarioByIdUseCase.getUsuarioById(usuarioId).map(usuario -> usuario.getLogin());
    }

    private static AlcanceLockUseCase.Alcance alcance(Integer lectivoId, Integer facultadId, Integer geograficaId) {
        return new AlcanceLockUseCase.Alcance(lectivoId, facultadId, geograficaId);
    }

    private static BloqueoProceso toBloqueo(Integer lectivoId, Integer facultadId, Integer geograficaId,
                                            String tipo, Long refId, String usuarioLogin) {
        return BloqueoProceso.builder()
                .lectivoId(lectivoId)
                .facultadId(facultadId)
                .geograficaId(geograficaId)
                .tipo(tipo)
                .refId(refId)
                .usuarioLogin(usuarioLogin)
                .build();
    }
}
