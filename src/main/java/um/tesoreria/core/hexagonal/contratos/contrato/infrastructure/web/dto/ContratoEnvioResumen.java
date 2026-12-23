package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ContratoEnvioResumen(OffsetDateTime acreditacion, Integer envio, Long cantidad, BigDecimal total) {
}
