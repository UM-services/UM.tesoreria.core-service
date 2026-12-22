package um.tesoreria.core.hexagonal.chequera.emision.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.emision.application.exception.EmisionException;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.FiltroGeneracion;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.GeneracionJob;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.in.GeneracionBorradoresUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.in.GeneracionProcesoUseCase;

@Component
@RequiredArgsConstructor
public class GeneracionProcesoUseCaseImpl implements GeneracionProcesoUseCase {

    private final GeneracionBorradoresUseCase useCase;

    @Override
    public Resultado iniciarEmisionDirectaInterna(Filtro filtro) {
        try {
            GeneracionJob job = useCase.iniciarEmisionDirectaInterna(FiltroGeneracion.builder()
                    .lectivoId(filtro.lectivoId())
                    .facultadId(filtro.facultadId())
                    .geograficaId(filtro.geograficaId())
                    .claseChequeraId(filtro.claseChequeraId())
                    .soloNoEnviadas(filtro.soloNoEnviadas())
                    .soloClasesEnviables(filtro.soloClasesEnviables())
                    .forzarDeuda(filtro.forzarDeuda())
                    .build(), null);
            return new Resultado(toJob(job), null, null);
        } catch (EmisionException e) {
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
        } catch (EmisionException e) {
            return false;
        }
    }

    private Job toJob(GeneracionJob job) {
        return new Job(job.getJobId(), job.getEstado().name(), job.getTotalTareas(), job.getTareasOk(),
                job.getTareasOmitidas(), job.getTareasError(), job.getMensaje());
    }
}
