package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.PreferenciasPendientesProperties;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.PreferenciasPendientesSweepService;

import java.util.concurrent.Semaphore;

/**
 * Disparador diario del barrido de preferencias pendientes.
 *
 * <p>No corre en testing ({@code app.testing=true}) ni con
 * {@code tesoreria.mercado-pago.preferencias.enabled=false}. Despacha a un executor propio para no
 * bloquear el scheduler de Spring.</p>
 */
@Component
@ConditionalOnProperty(name = "app.testing", havingValue = "false", matchIfMissing = true)
@Slf4j
public class PreferenciasPendientesScheduler {

    private final PreferenciasPendientesSweepService sweepService;
    private final PreferenciasPendientesProperties properties;
    private final TaskExecutor executor;
    private final Semaphore slots = new Semaphore(1);

    public PreferenciasPendientesScheduler(PreferenciasPendientesSweepService sweepService,
                                           PreferenciasPendientesProperties properties,
                                           @Qualifier("preferenciasSweepExecutor") TaskExecutor executor) {
        this.sweepService = sweepService;
        this.properties = properties;
        this.executor = executor;
    }

    @Scheduled(
            cron = "${tesoreria.mercadopago.preferencias.cron:0 0 5 * * *}",
            zone = "${tesoreria.mercadopago.preferencias.zone:America/Argentina/Buenos_Aires}")
    public void programar() {
        if (!properties.isEnabled()) {
            return;
        }
        if (!slots.tryAcquire()) {
            return;
        }
        try {
            executor.execute(() -> {
                try {
                    sweepService.ejecutar(false);
                } catch (RuntimeException e) {
                    log.error("Barrido de preferencias: falló la corrida diaria", e);
                } finally {
                    slots.release();
                }
            });
        } catch (RuntimeException e) {
            slots.release();
            throw e;
        }
    }

}
