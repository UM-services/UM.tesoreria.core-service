package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in;

/**
 * Pide a {@code tesoreria-mercadopago-service} la preferencia de pago de una reserva de vacante.
 * No participa de una transacción: el contexto referenciado ya debe estar commiteado porque la
 * creación de la preferencia dispara un {@code PATCH} de vuelta al core.
 */
public interface SendReservaVacantePreferenceUseCase {

    void send(Long mercadoPagoContextId, Object reservaVacante);

}
