package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model;

import java.util.List;

/**
 * Resultado del recálculo masivo de códigos de barras: cuántas cuotas se procesaron, cuántas se
 * recalcularon y cuáles se omitieron con su motivo (por ejemplo, datos incoherentes).
 */
public record RecalcularBarrasLoteResultado(
        int procesadas,
        int recalculadas,
        List<Omitida> omitidas) {

    public record Omitida(Long chequeraCuotaId, String motivo) {
    }
}
