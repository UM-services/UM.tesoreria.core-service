package um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.in;

/**
 * Recalcula el estado "pagado" de las cuotas de una chequera a partir de los
 * pagos registrados, igual que {@code clsCtlChequera.recalculatePago} del legacy.
 */
public interface RecalcularPagadoUseCase {

    /**
     * Recorre los pagos de la chequera y vuelve a marcar cada cuota afectada.
     *
     * @return cantidad de cuotas distintas recalculadas
     */
    int recalcular(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
}
