package um.tesoreria.core.hexagonal.mercadoPagoContext.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.UMPreferenceMPDto;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.FindByMercadoPagoContextIdUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.SendReservaVacantePreferenceUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoPreferenceGateway;

@Component
@RequiredArgsConstructor
public class SendReservaVacantePreferenceUseCaseImpl implements SendReservaVacantePreferenceUseCase {

    private final FindByMercadoPagoContextIdUseCase findByMercadoPagoContextIdUseCase;
    private final MercadoPagoPreferenceGateway preferenceGateway;

    @Override
    public void send(Long mercadoPagoContextId, Object reservaVacante) {
        var contexto = findByMercadoPagoContextIdUseCase.findByMercadoPagoContextId(mercadoPagoContextId);
        // Mismo wire format que cuando el contexto se devolvía recién creado: sin asociaciones
        // anidadas dentro de mercadoPagoContext (la reserva viaja en su propio campo).
        contexto.setChequeraCuota(null);
        contexto.setReservaVacante(null);
        var preference = UMPreferenceMPDto.builder()
                .mercadoPagoContext(contexto)
                .reservaVacante(reservaVacante)
                .build();
        preferenceGateway.createReservaVacantePreference(preference);
    }
}
