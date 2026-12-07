package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service.PoliticaArancelariaMasivaProperties;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in.PoliticaArancelariaMasivaUseCase;

/**
 * Disparador diario de la corrida masiva de P.A. sobre deuda vencida.
 *
 * <p>No corre en testing: {@code app.testing=true} (el compose local usa
 * {@code APP_TESTING=true}) impide que Spring registre el bean y, por lo tanto, el
 * {@link Scheduled}. En producción queda además apagado hasta que
 * {@code tesoreria.politica-arancelaria.masiva.enabled=true}.</p>
 *
 * <p>El worker que procesa el job sigue activo en testing para poder ejecutar una corrida
 * manual desde el endpoint.</p>
 */
@Component
@ConditionalOnProperty(name = "app.testing", havingValue = "false", matchIfMissing = true)
@RequiredArgsConstructor
@Slf4j
public class PoliticaArancelariaScheduler {

    private final PoliticaArancelariaMasivaUseCase masivaUseCase;
    private final PoliticaArancelariaMasivaProperties properties;

    @Scheduled(
            cron = "${tesoreria.politica-arancelaria.masiva.cron:0 30 2 * * *}",
            zone = "${tesoreria.politica-arancelaria.masiva.zone:America/Argentina/Buenos_Aires}")
    public void programar() {
        if (!properties.isEnabled()) {
            return;
        }
        try {
            masivaUseCase.iniciarProgramada();
        } catch (RuntimeException e) {
            log.error("P.A. masiva: falló el disparo diario", e);
        }
    }
}
