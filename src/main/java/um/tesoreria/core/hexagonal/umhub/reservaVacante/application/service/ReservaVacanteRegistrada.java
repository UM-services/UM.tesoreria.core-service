package um.tesoreria.core.hexagonal.umhub.reservaVacante.application.service;

import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;

/**
 * Resultado del registro transaccional de una reserva: la reserva ya persistida junto con el
 * contexto de Mercado Pago (también commiteado) que se usará para crear la preferencia fuera de
 * la transacción.
 */
public record ReservaVacanteRegistrada(ReservaVacante reservaVacante, Long mercadoPagoContextId) {
}
