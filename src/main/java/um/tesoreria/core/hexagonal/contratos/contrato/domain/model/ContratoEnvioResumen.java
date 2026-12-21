package um.tesoreria.core.hexagonal.contratos.contrato.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ContratoEnvioResumen(OffsetDateTime acreditacion, Integer envio, Long cantidad, BigDecimal total) {
}
