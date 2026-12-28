package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out;

import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.PreferenciaMercadoPago;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.UMPreferenceMPDto;

/** Creación de preferencias en tesoreria-mercadopago-service. */
public interface MercadoPagoPreferenceGateway {

    PreferenciaMercadoPago createPreference(UMPreferenceMPDto preference);

    void createReservaVacantePreference(UMPreferenceMPDto preference);

}
