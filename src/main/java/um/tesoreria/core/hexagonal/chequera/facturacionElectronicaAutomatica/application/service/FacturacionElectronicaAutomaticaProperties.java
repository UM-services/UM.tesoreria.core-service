package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.service;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** Configuración de la emisión automática de facturación electrónica. */
@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "tesoreria.facturacion-electronica.automatica")
public class FacturacionElectronicaAutomaticaProperties {

    private boolean enabled = true;
    private String zona = "America/Argentina/Buenos_Aires";
    private String cronDeteccion = "0 */5 * * * *";
    private String cronReconciliacion = "0 0 4 * * *";
    private int diasDeteccion = 7;
    private int diasReconciliacion = 90;
    private long workerDelayMs = 5000;
    private int loteWorker = 100;
    private int loteManual = 20;
    private long staleMinutes = 5;
    private int maxIntentos = 8;
    private List<Long> backoffMinutos = new ArrayList<>(List.of(1L, 5L, 15L, 60L, 360L));
    private int circuitBreakerFallos = 5;
    private long circuitBreakerPausaMinutos = 10;
    private long throttleMs = 0;
    private int comprobanteId = 14;
    private int tipoPagoMinimo = 2;

    public long backoffMinutosPara(int intento) {
        if (backoffMinutos == null || backoffMinutos.isEmpty()) {
            return 1L;
        }
        int indice = Math.max(0, Math.min(intento - 1, backoffMinutos.size() - 1));
        return backoffMinutos.get(indice);
    }
}
