package um.tesoreria.core.hexagonal.mercadoPagoContext.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.MercadoPagoCoreService;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.MercadoPagoProperties;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.DeudaMercadoPagoUseCase;

@Component
@RequiredArgsConstructor
public class DeudaMercadoPagoUseCaseImpl implements DeudaMercadoPagoUseCase {

    private final MercadoPagoProperties mercadoPagoProperties;
    private final MercadoPagoCoreService mercadoPagoCoreService;

    @Override
    public boolean isPreferenceOnDeuda() {
        return mercadoPagoProperties.isPreferenceOnDeuda();
    }

    @Override
    public MercadoPagoContext makePreference(Long chequeraCuotaId) {
        var response = mercadoPagoCoreService.makePreference(chequeraCuotaId);
        return response == null ? null : response.getMercadoPagoContext();
    }

    @Override
    public MercadoPagoContext makeContextCuota(Long chequeraCuotaId) {
        var response = mercadoPagoCoreService.makeContextCuota(chequeraCuotaId);
        return response == null ? null : response.getMercadoPagoContext();
    }

}
