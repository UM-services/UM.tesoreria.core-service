package um.tesoreria.core.hexagonal.contable.asientoIngreso.infrastructure.job;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.task.SyncTaskExecutor;
import org.springframework.dao.DataIntegrityViolationException;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.application.service.AsientoIngresoJobService;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.application.service.AsientoIngresoService;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoAccion;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoJob;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoJobTarea;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoResultado;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in.CancelarJobAsientoIngresoUseCase;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in.ConsultarAsientoIngresoUseCase;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in.ConsultarJobAsientoIngresoUseCase;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in.IniciarRegeneracionMasivaUseCase;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in.RegenerarAsientoIngresoUseCase;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsientoIngresoJobWorkerTest {

    private static final long JOB_ID = 10L;
    private static final OffsetDateTime FECHA =
            OffsetDateTime.of(2026, 12, 1, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock AsientoIngresoJobService jobService;
    @Mock RegenerarAsientoIngresoUseCase regenerarUseCase;
    @Mock ConsultarAsientoIngresoUseCase consultarUseCase;
    @Mock IniciarRegeneracionMasivaUseCase iniciarMasivaUseCase;
    @Mock ConsultarJobAsientoIngresoUseCase consultarJobUseCase;
    @Mock CancelarJobAsientoIngresoUseCase cancelarJobUseCase;

    private AsientoIngresoJobTarea tarea;
    private AsientoIngresoJobWorker worker;

    @BeforeEach
    void preparar() {
        AsientoIngresoService service = new AsientoIngresoService(consultarUseCase, regenerarUseCase,
                iniciarMasivaUseCase, consultarJobUseCase, cancelarJobUseCase);
        worker = new AsientoIngresoJobWorker(jobService, service, new SyncTaskExecutor(), 15, 30);
        tarea = AsientoIngresoJobTarea.builder()
                .tareaId(2430L)
                .jobId(JOB_ID)
                .fechaContable(FECHA)
                .tipoPagoId(18)
                .build();
    }

    private void jobConLaTarea() {
        when(jobService.reclamarSiguiente()).thenReturn(Optional.of(AsientoIngresoJob.builder()
                .jobId(JOB_ID)
                .build()));
        when(jobService.tareasPendientes(JOB_ID)).thenReturn(List.of(tarea));
        when(jobService.estaCancelado(JOB_ID)).thenReturn(false);
    }

    @Test
    void elMasivoComparteElReintentoAnteDuplicadoDeAsiento() {
        jobConLaTarea();
        AsientoIngresoResultado resultado = AsientoIngresoResultado.builder()
                .accion(AsientoIngresoAccion.GENERADO)
                .build();
        when(regenerarUseCase.regenerar(FECHA, 18))
                .thenThrow(new DataIntegrityViolationException(
                        "Duplicate entry '2026-12-01 00:00:00-184' for key 'fecha'"))
                .thenReturn(resultado);

        worker.despachar();

        verify(regenerarUseCase, times(2)).regenerar(FECHA, 18);
        verify(jobService).registrarTareaOk(JOB_ID, tarea, resultado);
        verify(jobService, never()).registrarTareaError(any(), any(), any(), any());
        verify(jobService).completar(JOB_ID);
    }

    @Test
    void duplicadoEnChequeraPagoAsientoSeRegistraComoRegeneracionFallidaSinReintentar() {
        jobConLaTarea();
        when(regenerarUseCase.regenerar(FECHA, 18))
                .thenThrow(new DataIntegrityViolationException(
                        "Duplicate entry '2-524-66-3-1-9-0-1' for key 'CPA_Fac_ID' "
                                + "[insert into chequera_pago_asiento ...]"));

        worker.despachar();

        verify(regenerarUseCase, times(1)).regenerar(FECHA, 18);
        verify(jobService).registrarTareaError(eq(JOB_ID), eq(tarea), eq("REGENERACION_FALLIDA"),
                contains("chequera_pago_asiento"));
        verify(jobService, never()).registrarTareaOk(any(), any(), any());
        verify(jobService).completar(JOB_ID);
    }

}
