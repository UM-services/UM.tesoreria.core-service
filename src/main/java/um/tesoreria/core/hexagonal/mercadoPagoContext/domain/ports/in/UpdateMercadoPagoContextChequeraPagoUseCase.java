package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in;

public interface UpdateMercadoPagoContextChequeraPagoUseCase {

    void updateChequeraPagoId(Long mercadoPagoContextId, Long chequeraPagoId);
}
