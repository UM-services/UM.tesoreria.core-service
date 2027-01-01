package um.tesoreria.core.client.tesoreria.facturador;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Cliente interno core → facturador para la emisión unitaria y consulta de comprobantes AFIP.
 */
@FeignClient(name = "tesoreria-facturador-service", contextId = "facturadorFacturacionClient",
        path = "/api/tesoreria/facturador", configuration = um.tesoreria.core.client.InternalServiceTokenFeignConfig.class)
public interface FacturadorFacturacionClient {

    @PostMapping("/emitir")
    FacturadorEmitirResponse emitir(@RequestBody FacturadorEmitirRequest request);

    @GetMapping("/consultar/{tipoAfip}/{puntoVenta}/{numeroComprobante}")
    FacturadorConsultarResponse consultar(@PathVariable("tipoAfip") Integer tipoAfip,
                                          @PathVariable("puntoVenta") Integer puntoVenta,
                                          @PathVariable("numeroComprobante") Long numeroComprobante);
}
