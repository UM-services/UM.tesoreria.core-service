package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** Configuración del paso de preferencias de Mercado Pago en la P.A. por persona. */
@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "tesoreria.politica-arancelaria.persona")
public class PoliticaArancelariaPersonaProperties {

    /**
     * Presupuesto máximo (ms) para verificar/actualizar las preferencias de la persona.
     * Al agotarse, se corta y las cuotas restantes se reportan como omitidas. 0 = sin límite.
     */
    private long preferenciasTimeoutMs = 120_000;

}
