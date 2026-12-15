package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.adapter;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.client.tesoreria.facturador.FacturadorReciboClient;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturadorReciboException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.EnviadorReciboPort;

@Component
@RequiredArgsConstructor
public class FacturadorReciboAdapter implements EnviadorReciboPort {

    private final FacturadorReciboClient client;

    @Override
    public String enviar(Long facturacionElectronicaId) {
        try {
            return client.sendOneByFacturacionElectronicaId(facturacionElectronicaId);
        } catch (FeignException e) {
            throw new FacturadorReciboException("No se pudo contactar al facturador", e);
        } catch (RuntimeException e) {
            throw new FacturadorReciboException("No se pudo contactar al facturador", e);
        }
    }
}
