package um.tesoreria.core.model.view;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Fila de {@code vw_contEnvios}: acreditación y número de envío con cantidad de facturas
 * y total acreditado (facturas con {@code cfa_pendiente = 0}).
 */
public record ContratoEnvioResumen(
        OffsetDateTime acreditacion,
        Integer envio,
        Long cantidad,
        BigDecimal total) {
}
