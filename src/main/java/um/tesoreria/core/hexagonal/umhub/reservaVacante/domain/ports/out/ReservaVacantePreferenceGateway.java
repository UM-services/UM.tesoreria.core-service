package um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out;

import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;

public interface ReservaVacantePreferenceGateway {

    /**
     * Persiste el contexto de Mercado Pago de la reserva. Se invoca dentro de la transacción de
     * registro: el contexto debe quedar commiteado antes de {@link #createPreference(Long, ReservaVacante)}.
     *
     * @return id del contexto de Mercado Pago creado
     */
    Long createContext(ReservaVacante reservaVacante);

    /**
     * Pide la preferencia en {@code tesoreria-mercadopago-service}. Tiene que ejecutarse fuera de
     * una transacción: el servicio de Mercado Pago actualiza el contexto por HTTP y necesita verlo
     * commiteado.
     */
    void createPreference(Long mercadoPagoContextId, ReservaVacante reservaVacante);
}
