package um.tesoreria.core.hexagonal.mercadoPagoContext.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.exception.MercadoPagoContextException;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.UpdateMercadoPagoContextChequeraPagoUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoContextRepository;

@Component
@RequiredArgsConstructor
public class UpdateMercadoPagoContextChequeraPagoUseCaseImpl
        implements UpdateMercadoPagoContextChequeraPagoUseCase {

    private final MercadoPagoContextRepository repository;

    @Override
    @Transactional
    public void updateChequeraPagoId(Long mercadoPagoContextId, Long chequeraPagoId) {
        var context = repository.findByMercadoPagoContextId(mercadoPagoContextId)
                .orElseThrow(() -> new MercadoPagoContextException("mercadoPagoContextId", mercadoPagoContextId));
        context.setChequeraPagoId(chequeraPagoId);
        repository.save(context);
    }
}
