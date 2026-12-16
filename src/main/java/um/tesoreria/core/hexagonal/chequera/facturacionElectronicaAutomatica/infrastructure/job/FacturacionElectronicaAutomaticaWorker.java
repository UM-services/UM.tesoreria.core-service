package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.service.DetectorFacturacionService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.service.EmisionFacturacionService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.service.FacturacionElectronicaAutomaticaProperties;

import java.util.concurrent.Semaphore;

/**
 * Jobs de la facturación automática: detector periódico, reconciliación diaria, worker de la cola
 * y recuperación de leases vencidos. Se desactivan en testing; los endpoints manuales siguen disponibles.
 */
@Component
@ConditionalOnProperty(name = "app.testing", havingValue = "false", matchIfMissing = true)
@Slf4j
public class FacturacionElectronicaAutomaticaWorker {

    private final DetectorFacturacionService detector;
    private final EmisionFacturacionService emision;
    private final FacturacionElectronicaAutomaticaProperties properties;
    private final TaskExecutor executor;
    private final Semaphore slots = new Semaphore(1);

    public FacturacionElectronicaAutomaticaWorker(
            DetectorFacturacionService detector,
            EmisionFacturacionService emision,
            FacturacionElectronicaAutomaticaProperties properties,
            @Qualifier("facturacionElectronicaAutomaticaExecutor") TaskExecutor executor) {
        this.detector = detector;
        this.emision = emision;
        this.properties = properties;
        this.executor = executor;
    }

    @Scheduled(fixedDelayString = "${tesoreria.facturacion-electronica.automatica.worker-delay-ms:5000}")
    public void despachar() {
        if (!properties.isEnabled() || !slots.tryAcquire()) {
            return;
        }
        try {
            executor.execute(() -> {
                try {
                    emision.procesarLote(properties.getLoteWorker());
                } catch (RuntimeException e) {
                    log.error("Facturación automática: falló el lote del worker", e);
                } finally {
                    slots.release();
                }
            });
        } catch (RuntimeException e) {
            slots.release();
            log.error("Facturación automática: no se pudo despachar el worker", e);
        }
    }

    @Scheduled(cron = "${tesoreria.facturacion-electronica.automatica.cron-deteccion:0 */5 * * * *}",
            zone = "${tesoreria.facturacion-electronica.automatica.zona:America/Argentina/Buenos_Aires}")
    public void detectar() {
        if (!properties.isEnabled()) {
            return;
        }
        try {
            detector.detectarReciente();
        } catch (RuntimeException e) {
            log.error("Facturación automática: falló la detección periódica", e);
        }
    }

    @Scheduled(cron = "${tesoreria.facturacion-electronica.automatica.cron-reconciliacion:0 0 4 * * *}",
            zone = "${tesoreria.facturacion-electronica.automatica.zona:America/Argentina/Buenos_Aires}")
    public void reconciliar() {
        if (!properties.isEnabled()) {
            return;
        }
        try {
            detector.detectarReconciliacion();
        } catch (RuntimeException e) {
            log.error("Facturación automática: falló la detección de reconciliación", e);
        }
    }

    @Scheduled(fixedDelayString = "${tesoreria.facturacion-electronica.automatica.recovery-delay-ms:300000}")
    public void recuperar() {
        if (!properties.isEnabled()) {
            return;
        }
        try {
            emision.recuperarVencidos();
        } catch (RuntimeException e) {
            log.error("Facturación automática: falló la recuperación de vencidos", e);
        }
    }
}
