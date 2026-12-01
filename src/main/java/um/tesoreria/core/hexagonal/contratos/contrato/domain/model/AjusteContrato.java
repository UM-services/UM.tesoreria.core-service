package um.tesoreria.core.hexagonal.contratos.contrato.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Resultado de un ajuste masivo de cánones (legacy `frmContratoAjustar`).
 *
 * <p>
 * Se replica el comportamiento del legacy: sólo se modifica el canon mensual del contrato
 * (`con_canonmensual`), calculado como {@code trunc(canonMensualSinAjuste * (1 + pct/100))};
 * los {@code contratoperiodo} ya generados no se recalculan.
 * </p>
 */
public record AjusteContrato(
        OffsetDateTime referencia,
        BigDecimal porcentaje,
        List<Item> items,
        BigDecimal totalAntes,
        BigDecimal totalDespues) {

    public record Item(
            Long contratoId,
            BigDecimal personaId,
            Integer documentoId,
            Integer facultadId,
            Integer geograficaId,
            OffsetDateTime desde,
            OffsetDateTime hasta,
            BigDecimal canonActual,
            BigDecimal canonSinAjuste,
            BigDecimal canonNuevo) {
    }
}
