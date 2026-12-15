package um.tesoreria.core.client.tesoreria.facturador;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Cliente interno core → facturador para el reenvío de un recibo electrónico.
 */
@FeignClient(name = "tesoreria-facturador-service", contextId = "facturadorReciboClient",
        path = "/api/tesoreria/facturador")
public interface FacturadorReciboClient {

    @GetMapping("/sendOne/recibo/{facturacionElectronicaId}")
    String sendOneByFacturacionElectronicaId(
            @PathVariable("facturacionElectronicaId") Long facturacionElectronicaId);
}
