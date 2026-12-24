package um.tesoreria.core.hexagonal.personas.persona.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.DeudaMercadoPagoUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaPreferenciaMercadoPago;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaMercadoPagoGateway;

@Component
@RequiredArgsConstructor
public class PersonaMercadoPagoGatewayAdapter implements PersonaMercadoPagoGateway {

    private final DeudaMercadoPagoUseCase deudaMercadoPagoUseCase;

    @Override
    public boolean isPreferenceOnDeuda() {
        return deudaMercadoPagoUseCase.isPreferenceOnDeuda();
    }

    @Override
    public PersonaPreferenciaMercadoPago makePreference(Long chequeraCuotaId) {
        var context = deudaMercadoPagoUseCase.makePreference(chequeraCuotaId);
        if (context == null) {
            return null;
        }
        return PersonaPreferenciaMercadoPago.builder()
                .mercadoPagoContextId(context.getMercadoPagoContextId())
                .fechaVencimiento(context.getFechaVencimiento())
                .importe(context.getImporte())
                .initPoint(context.getInitPoint())
                .build();
    }

    @Override
    public PersonaPreferenciaMercadoPago makeContextCuota(Long chequeraCuotaId) {
        var context = deudaMercadoPagoUseCase.makeContextCuota(chequeraCuotaId);
        if (context == null) {
            return null;
        }
        return PersonaPreferenciaMercadoPago.builder()
                .mercadoPagoContextId(context.getMercadoPagoContextId())
                .fechaVencimiento(context.getFechaVencimiento())
                .importe(context.getImporte())
                .initPoint(context.getInitPoint())
                .build();
    }

}
