package um.tesoreria.core.hexagonal.mercadoPagoContext.application.service;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** Configuración del barrido diario de preferencias pendientes (cola changed=1). */
@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "tesoreria.mercadopago.preferencias")
public class PreferenciasPendientesProperties {

    private boolean enabled = false;
    private String cron = "0 0 5 * * *";
    private String zone = "America/Argentina/Buenos_Aires";
    private int pageSize = 200;
    private long throttleMs = 200;
    private int maxPorCorrida = 20_000;
    private long timeoutMs = 10_800_000L;
    private int maxErroresConsecutivos = 20;

}
