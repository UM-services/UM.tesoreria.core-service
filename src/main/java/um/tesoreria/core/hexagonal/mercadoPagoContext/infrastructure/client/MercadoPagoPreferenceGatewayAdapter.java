package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.client.tesoreria.mercadopago.PreferenceClient;
import um.tesoreria.core.client.tesoreria.mercadopago.PreferenceVacanteClient;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.PreferenciaMercadoPago;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.UMPreferenceMPDto;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoPreferenceGateway;

@Component
@RequiredArgsConstructor
public class MercadoPagoPreferenceGatewayAdapter implements MercadoPagoPreferenceGateway {

    private final PreferenceClient preferenceClient;
    private final PreferenceVacanteClient preferenceVacanteClient;

    @Override
    public PreferenciaMercadoPago createPreference(UMPreferenceMPDto preference) {
        var response = preferenceClient.createPreference(preference);
        if (response == null) {
            return null;
        }
        return new PreferenciaMercadoPago(response.getPreferenceId(), response.getInitPoint(),
                response.getPreference());
    }

    @Override
    public void createReservaVacantePreference(UMPreferenceMPDto preference) {
        preferenceVacanteClient.createPreference(preference);
    }
}
