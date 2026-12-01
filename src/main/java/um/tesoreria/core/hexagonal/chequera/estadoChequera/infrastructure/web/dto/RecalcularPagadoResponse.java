package um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.dto;

/**
 * Resultado de recalcular el estado pagado de una chequera.
 *
 * @param cuotas cantidad de cuotas distintas que se volvieron a marcar
 */
public record RecalcularPagadoResponse(int cuotas) {
}
