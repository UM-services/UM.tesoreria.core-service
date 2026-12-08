package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.job;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.task.TaskExecutor;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.PreferenciasPendientesProperties;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.PreferenciasPendientesSweepService;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class PreferenciasPendientesSchedulerTest {

    @Mock
    private PreferenciasPendientesSweepService sweepService;

    @Mock
    private TaskExecutor executor;

    @Test
    void conElBarridoDeshabilitadoNoDespacha() {
        var properties = new PreferenciasPendientesProperties();
        new PreferenciasPendientesScheduler(sweepService, properties, executor).programar();

        verifyNoInteractions(executor);
    }

    @Test
    void conElBarridoHabilitadoDespachaLaCorrida() {
        var properties = new PreferenciasPendientesProperties();
        properties.setEnabled(true);
        var scheduler = new PreferenciasPendientesScheduler(sweepService, properties, executor);

        scheduler.programar();

        var captor = ArgumentCaptor.forClass(Runnable.class);
        verify(executor).execute(captor.capture());
        captor.getValue().run();
        verify(sweepService).ejecutar(false);
    }

}
