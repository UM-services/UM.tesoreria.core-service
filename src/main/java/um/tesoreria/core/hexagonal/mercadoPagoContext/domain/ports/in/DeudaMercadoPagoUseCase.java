package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in;

import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;

public interface DeudaMercadoPagoUseCase {

    boolean isPreferenceOnDeuda();

    MercadoPagoContext makePreference(Long chequeraCuotaId);

    MercadoPagoContext makeContextCuota(Long chequeraCuotaId);

}
