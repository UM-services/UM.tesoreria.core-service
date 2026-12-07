package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** Configuración de la corrida masiva de P.A. */
@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "tesoreria.politica-arancelaria.masiva")
public class PoliticaArancelariaMasivaProperties {

    private boolean enabled = false;
    private String cron = "0 30 2 * * *";
    private String zone = "America/Argentina/Buenos_Aires";
    private boolean dryRun = true;
    private int plazoDias = 10;
    private int pageSize = 200;
    private long throttleMs = 0;
    private long staleMinutes = 30;
    private long retentionDays = 90;
    private long delayMs = 5000;
}
