package um.tesoreria.core.hexagonal.chequera.envio.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.envio.application.exception.EnvioException;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioJob;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioOperacion;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.FiltroEnvio;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in.EnvioMasivoUseCase;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in.EnvioProcesoUseCase;

@Component
@RequiredArgsConstructor
public class EnvioProcesoUseCaseImpl implements EnvioProcesoUseCase {

    private final EnvioMasivoUseCase useCase;

    @Override
    public Resultado iniciarInterno(Filtro filtro) {
        try {
            EnvioJob job = useCase.iniciarInterno(FiltroEnvio.builder()
                    .operacion(EnvioOperacion.valueOf(filtro.operacion()))
                    .lectivoId(filtro.lectivoId())
                    .facultadId(filtro.facultadId())
                    .geograficaId(filtro.geograficaId())
                    .soloNoEnviadas(filtro.soloNoEnviadas())
                    .codigoBarras(filtro.codigoBarras())
                    .build(), null);
            return new Resultado(toJob(job), null, null);
        } catch (EnvioException e) {
            return new Resultado(null, e.getCodigo(), e.getMessage());
        }
    }

    @Override
    public Job resumen(Long jobId) {
        return toJob(useCase.resumen(jobId));
    }

    @Override
    public boolean cancelar(Long jobId) {
        try {
            useCase.cancelar(jobId);
            return true;
        } catch (EnvioException e) {
            return false;
        }
    }

    @Override
    public long contarMailingsActivos() {
        return useCase.contarMailingsActivos();
    }

    private Job toJob(EnvioJob job) {
        return new Job(job.getJobId(), job.getEstado().name(), job.getTotalTareas(), job.getTareasOk(),
                job.getTareasOmitidas(), job.getTareasError(), job.getMensaje());
    }
}
