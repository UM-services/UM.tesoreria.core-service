package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model;

/**
 * Resumen de una corrida del barrido diario de preferencias pendientes.
 *
 * @param motivoCorte FIN, MAXIMO, TIEMPO, ERRORES o EN_CURSO
 */
public record ResumenSweepPreferencias(boolean dryRun,
                                       int procesadas,
                                       int creadas,
                                       int actualizadas,
                                       int consistentes,
                                       int omitidas,
                                       int errores,
                                       String motivoCorte,
                                       long duracionMs) {
}
