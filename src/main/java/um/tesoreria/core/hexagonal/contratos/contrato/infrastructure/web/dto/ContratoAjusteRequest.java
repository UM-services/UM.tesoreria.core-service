package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Ajuste masivo de cánones: porcentaje a aplicar sobre los contratos ajustables cuya
 * vigencia alcance la fecha de referencia.
 */
public record ContratoAjusteRequest(
        OffsetDateTime referencia,
        BigDecimal porcentaje) {
}
